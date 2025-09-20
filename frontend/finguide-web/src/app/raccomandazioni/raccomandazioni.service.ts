import { Injectable, Signal, signal, WritableSignal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { ProfileRequest, PortfolioRecommendation, PortfolioPosition } from './raccomandazioni.models';

@Injectable({ providedIn: 'root' })
export class RaccomandazioniService {

    private readonly apiUrl = '/api/recommendations';

    readonly _confidence = signal(0.00);
    readonly _avgFees = signal(0.00);
    readonly _avgRoi = signal(0.00);
    readonly _allocation: WritableSignal<{ label: string, valuePct: number }[]> = signal([]);
    readonly _positions: WritableSignal<PortfolioPosition[]> = signal([]);
    readonly _top3 = signal(0.00);
    readonly _enp = signal(0.00);

    constructor(private http: HttpClient) { }

    getRecommendation(profile: ProfileRequest): Observable<PortfolioRecommendation> {
        return this.http.post<PortfolioRecommendation>(this.apiUrl, profile).pipe(
            tap(response => {
                this._confidence.set(response.confidence * 100);
                this._avgFees.set(this.calculateAvgFees(response));
                this._avgRoi.set(this.calculateAvgRoi(response));
                this._allocation.set(this.allocationByCategory(response.positions));
                this._positions.set(response.positions);
                this._enp.set(this.calcENP(response.positions));
                this._top3.set(this.calcTopNConcentration(response.positions, 3));
            })
        );
    }

    calculateAvgFees(portfolio: PortfolioRecommendation): number {
        const weightedFeeBps = portfolio.positions.reduce(
            (sum, p) => sum +
                (p.feeBps * p.weightPct), 0) /
            portfolio.positions.reduce((sum, p) => sum + p.weightPct, 0);
        return weightedFeeBps / 100;
    }

    calculateAvgRoi(portfolio: PortfolioRecommendation): number {
        return portfolio.positions
            .reduce((sum, p) => sum + (p.expectedReturnPct * p.weightPct), 0)
            / portfolio.positions.reduce((sum, p) => sum + p.weightPct, 0);
    }

    allocationByCategory(positions: PortfolioPosition[]): { label: string, valuePct: number }[] {
        const agg = new Map<string, number>();
        let total = 0;

        for (const p of positions) {
            const w = Number(p.weightPct) || 0;
            total += w;
            agg.set(p.category, (agg.get(p.category) ?? 0) + w);
        }

        if (total === 0) return Array.from(agg, ([label]) => ({ label, valuePct: 0 }));

        return Array.from(agg, ([label, sum]) => ({
            label,
            valuePct: +(sum / total * 100).toFixed(2)
        }));
    }

    calcENP(positions: { weightPct: number }[]): number {
        if (!positions?.length) return 0;
        const total = positions.reduce((s, p) => s + (p.weightPct || 0), 0);
        if (total <= 0) return 0;
        const hhi = positions.reduce((s, p) => {
            const w = (p.weightPct || 0) / total; 
            return s + w * w;
        }, 0);
        return 1 / hhi; 
    }

    calcTopNConcentration(positions: { weightPct: number }[], n = 3): number {
        if (!positions?.length) return 0;
        const total = positions.reduce((s, p) => s + (p.weightPct || 0), 0) || 1;
        return positions
            .map(p => p.weightPct || 0)
            .sort((a, b) => b - a)
            .slice(0, n)
            .reduce((s, w) => s + w, 0) * (100 / total); 
    }

}

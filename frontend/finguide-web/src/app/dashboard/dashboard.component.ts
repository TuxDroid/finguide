import { DecimalPipe } from "@angular/common";
import { AfterViewInit, Component, computed, effect, ElementRef, inject, Input, OnDestroy, ViewChild } from "@angular/core";
import { MatCardModule } from "@angular/material/card";
import { Chart, PieController, ArcElement, Tooltip, Legend } from 'chart.js';
import { PortfolioRecommendation } from "../raccomandazioni/raccomandazioni.models";
import { RaccomandazioniService } from "../raccomandazioni/raccomandazioni.service";

Chart.register(PieController, ArcElement, Tooltip, Legend);

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    MatCardModule,
    DecimalPipe
  ],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements AfterViewInit, OnDestroy {

  private readonly _service = inject(RaccomandazioniService);

  confidence = this._service._confidence;
  avgFees = this._service._avgFees;
  expReturn = this._service._avgRoi;
  allocation = this._service._allocation;
  enp = this._service._enp;
  top3 = this._service._top3;

  @Input() simulazione: PortfolioRecommendation | null = null;

  @ViewChild('pieCanvas', { static: true }) pieCanvas!: ElementRef<HTMLCanvasElement>;
  private chart?: Chart;

  constructor() {

    effect(() => {
      const slices = this.allocation();
      if (!this.chart || slices.length === 0) return;

      this.chart.data.labels = slices.map(s => s.label);
      (this.chart.data.datasets[0].data as number[]) = slices.map(s => s.valuePct);
      this.chart.data.datasets[0].backgroundColor = [
        '#42a5f5', '#66bb6a', '#ffa726', '#ab47bc', '#26c6da', '#ef5350'
      ];
      this.chart.options.plugins = {
        legend: { position: 'bottom', labels: { color: '#fff', font: { weight: 'bold' } } },
        tooltip: { enabled: true }
      };
      this.chart.update();
    });

  }

  ngAfterViewInit(): void {
    const ctx = this.pieCanvas.nativeElement.getContext('2d');
    if (!ctx) return;

    this.chart = new Chart(ctx, {
          type: 'doughnut',
          data: {
            labels: ['In attesa...'],  
            datasets: [{
              data: [100],             
              backgroundColor: ['#e0e0e0'], 
              borderWidth: 0
            }]
          },
          options: {
            responsive: true,
            plugins: {
              legend: {
                display: true,
                position: 'bottom',
                labels: {
                  color: '#fff',
                  font: { weight: 'bold' }
                }
              },
              tooltip: {
                enabled: false,
                backgroundColor: '#232733',
                titleColor: '#fff',
                bodyColor: '#fff'
              }
            }
          }
        });

  }

  ngOnDestroy(): void {
    this.chart?.destroy();
  }
}
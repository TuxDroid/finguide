
export type Risk = 'LOW' | 'MEDIUM' | 'HIGH';
export type Horizon = 'SHORT' | 'MEDIUM' | 'LONG';
export type Liquidity = 'LOW' | 'MEDIUM' | 'HIGH';
export type Esg = 'NONE' | 'NEUTRAL' | 'HIGH';

export interface Categories {
    categories: string[];
}

export interface ProfileRequest {
    risk: Risk;
    horizon: Horizon;
    liquidity: Liquidity;
    age: number;
    targetReturnPct: number;
    esgPreference: Esg;
    categoryCaps: Record<string, number>;
    minPositions: number;
    maxPositions: number;
}

export interface PortfolioPosition {
  extId: string;
  name: string;
  category: string;
  feeBps: number;
  expectedReturnPct: number;
  esgScore: number;
  weightPct: number;
  score: number;
  explain: Record<string, number>;
}

export interface PortfolioRecommendation {
  confidence: number;
  positions: PortfolioPosition[];
}

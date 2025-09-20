export interface Article {
  id: string;
  url: string;
  title: string;
  summary?: string;
  source: string;
  language: 'it'|'en'|string;
  tickers?: string[];
  publishedAt: string; 
  createdAt?: string; 
}

export interface SearchResponse<T> {
  items: T[];
  nextAfterId?: string | null;
  nextAfterPublished?: string | null;
}


export interface SearchParams {
  q?: string;
  lang?: 'it'|'en';
  from?: string; 
  to?: string;  
  tickers?: string[];
  afterPublished?: string;
  afterId?: string;
  limit?: number;
}
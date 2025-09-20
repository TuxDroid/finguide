
import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { Article, SearchParams, SearchResponse } from './article.model';

@Injectable({ providedIn: 'root' })
export class NewsService {
  private base = `/api/news`;
  constructor(private http: HttpClient) {}

  search(params: SearchParams = {}): Observable<SearchResponse<Article>> {
    let hp = new HttpParams();
    const add = (k: string, v: string|number|undefined|null) => {
      if (v === undefined || v === null || v === '') return;
      hp = hp.append(k, String(v));
    };
    add('q', params.q?.trim());
    add('lang', params.lang);
    add('from', params.from);
    add('to', params.to);
    (params.tickers ?? []).forEach(t => add('tickers', t));
    add('afterPublished', params.afterPublished);
    add('afterId', params.afterId);
    add('limit', params.limit ?? 30);

    return this.http.get<SearchResponse<Article>>(this.base, { params: hp })
      .pipe(
        catchError(err => {
          console.error('NewsService.search error', err);
          return throwError(() => err);
        })
      );
  }
}
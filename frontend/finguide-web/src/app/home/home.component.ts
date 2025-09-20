import { CommonModule } from '@angular/common';
import { Component, computed, effect, inject, signal } from '@angular/core';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatChipsModule } from '@angular/material/chips';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RelativeTimePipe } from './relative-time.pipe';
import { NewsService } from './news.service';
import { Article, SearchParams } from './article.model';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule,
    MatToolbarModule, MatIconModule, MatButtonModule,
    MatProgressBarModule, MatCardModule, MatFormFieldModule,
    MatInputModule, MatButtonToggleModule, MatChipsModule, MatSnackBarModule,
    RelativeTimePipe
  ],
  template: `

<section class="filters">
  <mat-form-field appearance="outline" class="f q">
    <mat-label>Cerca</mat-label>
    <input matInput [formControl]="form.controls.q" placeholder='es. "tassi BCE" OR spread'>
    <button mat-icon-button matSuffix (click)="reload(true)" aria-label="Cerca">
      <mat-icon>search</mat-icon>
    </button>
  </mat-form-field>

  <mat-button-toggle-group [value]="form.controls.lang.value"
                           (change)="form.controls.lang.setValue($event.value)">
    <mat-button-toggle [value]="''">Tutte</mat-button-toggle>
    <mat-button-toggle value="it">IT</mat-button-toggle>
    <mat-button-toggle value="en">EN</mat-button-toggle>
  </mat-button-toggle-group>

  <mat-form-field appearance="outline" class="f">
    <mat-label>Tickers (CSV)</mat-label>
    <input matInput [formControl]="form.controls.tickersCsv" placeholder="AAPL,MSFT,ENEL.MI">
  </mat-form-field>

  <mat-form-field appearance="outline" class="f">
    <mat-label>Da</mat-label>
    <input matInput type="datetime-local" [formControl]="form.controls.from">
  </mat-form-field>

  <mat-form-field appearance="outline" class="f">
    <mat-label>A</mat-label>
    <input matInput type="datetime-local" [formControl]="form.controls.to">
  </mat-form-field>

  <button mat-stroked-button (click)="clearFilters()">Pulisci</button>
</section>

<mat-progress-bar *ngIf="loading()" mode="indeterminate"></mat-progress-bar>

<section class="content" *ngIf="!loading()">
  <p class="empty" *ngIf="!items().length && !error()">Nessun risultato 🤷</p>

  <ng-container *ngFor="let a of items()">
    <mat-card class="news-card">
      <a class="title" (click)="open(a.url)">{{ a.title }}</a>
      <div class="meta">
        <span class="chip src">{{ a.source }}</span>
        <span class="sep">•</span>
        <span>{{ a.publishedAt | date:'dd/MM HH:mm':'Europe/Rome' }}</span>
        <span class="sep">•</span>
        <span class="muted">{{ a.publishedAt | relativeTime }}</span>
        <span class="sep" *ngIf="a.language">•</span>
        <span class="chip" *ngIf="a.language">{{ a.language.toUpperCase() }}</span>
        <mat-chip-listbox *ngIf="a.tickers?.length" class="tickers" aria-label="tickers">
          <mat-chip-option *ngFor="let t of a.tickers">{{ t }}</mat-chip-option>
        </mat-chip-listbox>
      </div>
      <p class="summary" *ngIf="a.summary">{{ a.summary }}</p>
      <div class="actions">
        <button mat-button color="primary" (click)="open(a.url)">Apri</button>
      </div>
    </mat-card>
  </ng-container>

  <div class="loadmore" *ngIf="nextAfterId()">
    <button mat-raised-button color="primary" [disabled]="loading()" (click)="reload(false)">
      Carica altri
    </button>
  </div>
</section>

  `,
  styles: [`
    .appbar { position: sticky; top: 0; z-index: 10; }
.brand { font-weight: 700; letter-spacing: 0.3px; }
.spacer { flex: 1 1 auto; }

.filters {
  display: grid;
  grid-template-columns: 1fr auto 1fr 220px 220px auto;
  gap: 12px;
  align-items: center;
  padding: 16px;
}
.filters .f.q { grid-column: 1 / span 1; min-width: 280px; }
.filters .f { min-width: 220px; }

.content { max-width: 960px; margin: 0 auto; padding: 16px; }
.news-card { margin: 12px 0; }
.title { font-weight: 700; font-size: 18px; cursor: pointer; text-decoration: none; }
.meta { font-size: 12px; opacity: .8; display: flex; flex-wrap: wrap; gap: 6px; align-items: center; margin-top: 6px; }
.muted { opacity: .7; }
.sep { opacity: .5; }

.chip { border: 1px solid #ddd; border-radius: 10px; padding: 0 6px; }
.chip.src {
  background: var(--mat-sys-primary);
  color: var(--mat-sys-on-primary);
  border-color: transparent;
}

.summary { margin: 10px 0 6px; }
.tickers { margin-left: 8px; }

.loadmore { display: flex; justify-content: center; padding: 16px 0 32px; }

.empty { text-align: center; opacity: .7; padding: 32px 0; }

@media (max-width: 900px) {
  .filters { grid-template-columns: 1fr 1fr; }
}

  `]
})
export class HomeComponent {

    private api = inject(NewsService);
  private snack = inject(MatSnackBar);
  private fb = inject(FormBuilder);

  items = signal<Article[]>([]);
  loading = signal<boolean>(false);
  error = signal<string | null>(null);
  nextAfterId = signal<string | null>(null);
  nextAfterPublished = signal<string | null>(null);

  form = this.fb.nonNullable.group({
    q: [''],
    lang: <'it'|'en'|''>'',
    tickersCsv: [''],
    from: [''], // ISO yyyy-MM-ddTHH:mm
    to:   ['']  // ISO
  });

  params = computed<SearchParams>(() => {
    const f = this.form.getRawValue();
    const tickers = f.tickersCsv.split(',').map(s => s.trim()).filter(Boolean);
    return {
      q: f.q.trim(),
      lang: (f.lang || undefined) as any,
      from: f.from || undefined,
      to:   f.to || undefined,
      tickers: tickers.length ? tickers : undefined,
      limit: 30
    };
  });

  ngOnInit() {
    // prima load
    this.reload(true);

    // ricarica quando cambiano i filtri (debounce semplice via effect + timeout)
    let t: any;
    effect(() => {
      // legge params (traccia dipendenze)
      this.params();
      clearTimeout(t);
      t = setTimeout(() => this.reload(true), 350);
    });
  }

  reload(reset: boolean) {
    if (this.loading()) return;
    this.loading.set(true);
    this.error.set(null);

    const p = { ...this.params() };
    if (!reset) {
      p.afterId = this.nextAfterId() || undefined;
      p.afterPublished = this.nextAfterPublished() || undefined;
    } else {
      this.nextAfterId.set(null);
      this.nextAfterPublished.set(null);
    }

    this.api.search(p).subscribe({
      next: res => {
        this.items.set(reset ? res.items : [...this.items(), ...res.items]);
        this.nextAfterId.set(res.nextAfterId ?? null);
        this.nextAfterPublished.set(res.nextAfterPublished ?? null);
        this.loading.set(false);
      },
      error: err => {
        const msg = err?.error?.message || 'Errore durante il caricamento';
        this.error.set(msg);
        this.loading.set(false);
        this.snack.open(msg, 'Chiudi', { duration: 5000 });
      }
    });
  }

  clearFilters() {
    this.form.reset({ q: '', lang: '', tickersCsv: '', from: '', to: '' });
  }

  open(url: string) {
    window.open(url, '_blank', 'noopener');
  }

}

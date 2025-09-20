import { Component, inject } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { MatSliderModule } from '@angular/material/slider';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatStepperModule } from '@angular/material/stepper';
import { CategoriesService } from './categorie.service';
import { AvailableCategoriesPipe } from './available-categories.pipe';
import { map, take } from 'rxjs';
import { DashboardComponent } from "../dashboard/dashboard.component";
import { RaccomandazioniService } from './raccomandazioni.service';
import { PortfolioDetailsComponent } from '../portfolio-details/portfolio-details.component';

@Component({
  selector: 'app-raccomandazioni',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatSelectModule,
    MatTableModule,
    MatSliderModule,
    ReactiveFormsModule,
    MatStepperModule,
    FormsModule,
    AvailableCategoriesPipe,
    DashboardComponent,
    PortfolioDetailsComponent
],
  templateUrl: './raccomandazioni.component.html',
  styleUrls: ['./raccomandazioni.component.scss']
})
export class RaccomandazioniComponent {

  private _recommendationService = inject(RaccomandazioniService);
  private _categoriesService = inject(CategoriesService);
  readonly categories$ = this._categoriesService.getCategories().pipe(
    map(catObj => catObj.categories)
  );

  categoryCapsArray: { category: string; cap: number }[] = [];
  displayedColumns: string[] = [
    'name', 'category', 'weightPct', 'expectedReturnPct', 'feeBps', 'esgScore', 'score'
  ];

  riskMap = ['LOW', 'MEDIUM', 'HIGH'];
  horizonMap = ['SHORT', 'MEDIUM', 'LONG'];
  liquidityMap = ['LOW', 'MEDIUM', 'HIGH'];
  esgMap = ['NONE', 'NEUTRAL', 'HIGH'];

  request: FormGroup;


  constructor(private fb: FormBuilder) {

    this.request = this.fb.group({
      age: [30, Validators.required],
      risk: ['MEDIUM', Validators.required],
      horizon: ['LONG', Validators.required],
      liquidity: ['MEDIUM', Validators.required],
      targetReturnPct: [5, [Validators.required, Validators.min(0), Validators.max(100)]],

      minPositions: [1],
      maxPositions: [10],
      esgPreference: ['NEUTRAL'],
      categoryCaps: [null]
    });

  }

  isCategoryDisabled(category: string, currentIndex: number): boolean {
    return this.categoryCapsArray.some((row: { category: string, cap: number }, idx: number) => row.category === category && idx !== currentIndex);
  }

  addCategoryCap() {
    this.categories$.pipe(take(1)).subscribe(cats => {
      const availableCategories = cats.filter(cat => !this.categoryCapsArray.some(row => row.category === cat));
      if (availableCategories.length > 0) {
        this.categoryCapsArray.push({ category: availableCategories[0], cap: 0 });
        this.syncCategoryCapsToForm();
      }
    });
  }

  syncCategoryCapsToForm() {
    const caps: Record<string, number> = {};
    for (const row of this.categoryCapsArray) {
      if (row.category && row.cap != null) {
        caps[row.category] = row.cap;
      }
    }
    this.request.get('categoryCaps')?.setValue(caps);
  }

  ngDoCheck() {
    this.syncCategoryCapsToForm();
  }

  removeCategoryCap(index: number) {
    this.categoryCapsArray.splice(index, 1);
  }

  usedCategories(currentIndex: number): string[] {
    return this.categoryCapsArray
      .filter((row, idx) => idx !== currentIndex)
      .map(row => row.category);
  }

  onSubmit() {
    this._recommendationService.getRecommendation(this.request.value).subscribe();
  }
}

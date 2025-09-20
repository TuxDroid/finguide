import { CommonModule } from '@angular/common';
import { AfterViewInit, Component, effect, inject, ViewChild } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { RaccomandazioniService } from '../raccomandazioni/raccomandazioni.service';
import { PortfolioPosition } from '../raccomandazioni/raccomandazioni.models';

@Component({
  selector: 'app-portfolio-details',
    standalone: true,
    imports: [
        CommonModule, MatCardModule, MatTableModule, MatPaginatorModule, MatSortModule
    ],
  templateUrl: './portfolio-details.component.html',
  styleUrls: ['./portfolio-details.component.scss']
})
export class PortfolioDetailsComponent implements AfterViewInit {
  
  private _portfolioService = inject(RaccomandazioniService); 

  displayedColumns: string[] = [
    'extId','name','category','weightPct','feeBps','expectedReturnPct','score'
  ];
  dataSource = new MatTableDataSource<PortfolioPosition>([]);

  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;

  constructor() {
    effect(() => {
      const rows = this._portfolioService._positions(); 
      if (!rows) return;
      this.dataSource.data = rows;
    });
  }

  ngAfterViewInit(): void {
    this.dataSource.paginator = this.paginator;
    this.dataSource.sort = this.sort;
  }

}

import { HttpClient } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { Categories } from "./raccomandazioni.models";

@Injectable({ providedIn: 'root' })
export class CategoriesService {
  private readonly apiUrl = '/api/categories';

  constructor(private http: HttpClient) {}


  getCategories(): Observable<Categories> {
    return this.http.get<Categories>(`${this.apiUrl}`);
  }
  
}
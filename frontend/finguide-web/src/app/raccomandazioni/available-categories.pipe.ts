import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'availableCategories',
  standalone: true
})
export class AvailableCategoriesPipe implements PipeTransform {
  transform(categories: string[], used: string[], current?: string): string[] {
    if (!categories) return [];
    return categories.filter(cat => !used.includes(cat) || cat === current);
  }
}

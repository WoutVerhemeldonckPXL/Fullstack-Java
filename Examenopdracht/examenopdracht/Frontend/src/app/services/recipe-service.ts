import { Recipe } from '../dto/Recipe';
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class RecipeService {
  private gateway_url: string = 'http://localhost:9000/gateway';
  private http = inject(HttpClient);

  getRecipes() {
    return this.http.get<Recipe[]>(this.gateway_url);
  }
}

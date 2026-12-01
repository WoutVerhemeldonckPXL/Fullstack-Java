import type { Recipe } from '../dto/Recipe';
import { patchState, signalStore, withMethods, withState } from '@ngrx/signals';
import { RecipeService } from '../services/recipe-service';
import { inject } from '@angular/core';
import { rxMethod } from '@ngrx/signals/rxjs-interop';
import { pipe, concatMap, tap } from 'rxjs';
import { tapResponse } from '@ngrx/operators';

export interface RecipeState {
  recipes: Recipe[];
  loading: boolean;
  error: string | null;
}

export const initialState: RecipeState = {
  recipes: [],
  loading: false,
  error: null,
};

export const RecipeStore = signalStore(
  { providedIn: 'root' },
  withState(initialState),
  withMethods((store, recipeService = inject(RecipeService)) => {
    const getWeekRecipes = rxMethod<Recipe>(
      pipe(
        tap(() =>
          patchState(store, {
            loading: true,
            error: null,
          }),
        ),
        concatMap(() =>
          recipeService.getRecipes().pipe(
            tapResponse({
              next: (recipes) => {
                patchState(store, { recipes });
              },
              error: () => {
                patchState(store, {
                  error: 'Could not load recipes.',
                });
              },
              finalize: () => {
                patchState(store, { loading: false });
              },
            }),
          ),
        ),
      ),
    );
    return { getWeekRecipes };
  }),
);

import { Routes } from '@angular/router';
import { AppComponent } from './app.component';

export const routes: Routes = [
  { path: '', redirectTo: '/products', pathMatch: 'full' },
  { path: 'products', component: AppComponent },
  { path: 'add-product', component: AppComponent },
  { path: 'product-details/:id', component: AppComponent }
];

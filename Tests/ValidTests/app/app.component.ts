import { Component } from '@angular/core';
import { Router, RouterLink, RouterModule, RouterOutlet } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { KeyValuePipe, NgFor, NgIf, NgTemplateOutlet } from '@angular/common';
import { routes } from './app.routes';


@Component({
  selector: 'app-root',
  standalone: true,
  imports: [FormsModule, RouterModule, NgFor, NgIf],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})

export class AppComponent {
  title = 'Product Management System';

  products = [
    { id: 1, name: 'MacBook M3 Pro', description: 'Latest Apple Silicon - Model 2024', price: 2499, image: 'https://cdn.arstechnica.net/wp-content/uploads/2023/11/IMG_1415.jpeg' },
    { id: 2, name: 'Lenovo Legion 7', description: 'Gaming Beast - Model 2025', price: 1899, image: 'https://i.pcmag.com/imagery/reviews/00FoSmoRUFmf56h19nzQfcw-4.jpg' },
    { id: 3, name: 'ASUS ROG Strix G16', description: 'Ultimate Gaming Experience - Model 2024', price: 1699, image: 'https://www.notebookcheck.net/fileadmin/Notebooks/Asus/ROG_Strix_G16_G614JZ/Asus_ROG_Strix_13.jpg' },
    { id: 4, name: 'Dell XPS 15', description: 'Professional Workstation - Model 2024', price: 2199, image: 'https://www.techadvisor.com/wp-content/uploads/2022/06/dell_xps_15__2020__review.jpg?quality=50&strip=all' },
  ];

  selectedProduct: any = null;
  isAdmin: boolean = true;
  totalProducts: number = 3;
  averagePrice: number = 2074;
  version: string = '2.0.0';

  selectProduct(product: any) {
    this.selectedProduct = product;
  }
}

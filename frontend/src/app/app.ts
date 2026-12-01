import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Category, Customer, Order, Product } from './models/api.models';
import { EcommerceApiService } from './services/ecommerce-api.service';

type Section = 'customers' | 'catalog' | 'orders';

@Component({
  imports: [CommonModule, FormsModule],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App implements OnInit {
  section: Section = 'customers';
  customers: Customer[] = [];
  categories: Category[] = [];
  products: Product[] = [];
  orders: Order[] = [];
  notice = '';
  error = '';

  customerForm = { name: '', address: '', email: '', phone: '' };
  categoryForm = { name: '', description: '' };
  productForm = { categoryId: '', name: '', price: 0, stockQuantity: 0, status: 'AVAILABLE' };
  orderForm = {
    customerId: '',
    deliveryDate: this.defaultDeliveryDate(),
    deliveryAddress: '',
    firstProductId: '',
    firstQuantity: 1,
    secondProductId: '',
    secondQuantity: 1,
  };

  constructor(
    private readonly api: EcommerceApiService,
    private readonly changeDetector: ChangeDetectorRef,
  ) {}

  ngOnInit(): void {
    this.refreshAll();
  }

  refreshAll(): void {
    this.loadCustomers();
    this.loadCatalog();
    this.loadOrders();
  }

  selectSection(section: Section): void {
    this.section = section;
    this.clearMessages();
  }

  createCustomer(): void {
    this.clearMessages();
    this.api.createCustomer(this.customerForm).subscribe({
      next: () => {
        this.customerForm = { name: '', address: '', email: '', phone: '' };
        this.notice = 'Le client a été créé.';
        this.changeDetector.markForCheck();
        this.loadCustomers();
      },
      error: (error: unknown) => this.showError(error),
    });
  }

  createCategory(): void {
    this.clearMessages();
    this.api.createCategory(this.categoryForm).subscribe({
      next: () => {
        this.categoryForm = { name: '', description: '' };
        this.notice = 'La catégorie a été créée.';
        this.changeDetector.markForCheck();
        this.loadCatalog();
      },
      error: (error: unknown) => this.showError(error),
    });
  }

  createProduct(): void {
    this.clearMessages();
    this.api.createProduct(this.productForm).subscribe({
      next: () => {
        this.productForm = { categoryId: '', name: '', price: 0, stockQuantity: 0, status: 'AVAILABLE' };
        this.notice = 'Le produit a été créé.';
        this.changeDetector.markForCheck();
        this.loadCatalog();
      },
      error: (error: unknown) => this.showError(error),
    });
  }

  createOrder(): void {
    this.clearMessages();
    const lines = [
      { productId: this.orderForm.firstProductId, quantity: this.orderForm.firstQuantity },
      { productId: this.orderForm.secondProductId, quantity: this.orderForm.secondQuantity },
    ].filter((line) => line.productId);

    if (lines.length < 2) {
      this.error = 'Une commande doit contenir au moins deux lignes de produit.';
      this.changeDetector.markForCheck();
      return;
    }

    const payload = {
      customerId: this.orderForm.customerId,
      deliveryDate: this.orderForm.deliveryDate,
      deliveryAddress: this.orderForm.deliveryAddress,
      lines: lines.map((line) => {
        const product = this.products.find((item) => item.id === line.productId)!;
        return {
          productId: product.id,
          quantity: line.quantity,
          unitPrice: product.price,
          discountPercent: 0,
        };
      }),
    };

    this.api.createOrder(payload).subscribe({
      next: () => {
        this.notice = 'La commande a été créée.';
        this.changeDetector.markForCheck();
        this.orderForm = {
          customerId: '',
          deliveryDate: this.defaultDeliveryDate(),
          deliveryAddress: '',
          firstProductId: '',
          firstQuantity: 1,
          secondProductId: '',
          secondQuantity: 1,
        };
        this.loadOrders();
      },
      error: (error: unknown) => this.showError(error),
    });
  }

  categoryName(categoryId: string): string {
    return this.categories.find((category) => category.id === categoryId)?.name ?? '—';
  }

  private loadCustomers(): void {
    this.api.getCustomers().subscribe({
      next: (customers) => {
        this.customers = customers;
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => this.showError(error),
    });
  }

  private loadCatalog(): void {
    this.api.getCategories().subscribe({
      next: (categories) => {
        this.categories = categories;
        this.changeDetector.markForCheck();
        this.api.getProducts().subscribe({
          next: (products) => {
            this.products = products;
            this.changeDetector.markForCheck();
          },
          error: (error: unknown) => this.showError(error),
        });
      },
      error: (error: unknown) => this.showError(error),
    });
  }

  private loadOrders(): void {
    this.api.getOrders().subscribe({
      next: (orders) => {
        this.orders = orders;
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => this.showError(error),
    });
  }

  private showError(error: unknown): void {
    const response = error as { error?: { detail?: string; message?: string }; message?: string };
    this.error = response.error?.detail ?? response.error?.message ?? response.message ?? 'Erreur de communication avec les services.';
    this.notice = '';
    this.changeDetector.markForCheck();
  }

  private clearMessages(): void {
    this.error = '';
    this.notice = '';
  }

  private defaultDeliveryDate(): string {
    return new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString().slice(0, 16);
  }
}

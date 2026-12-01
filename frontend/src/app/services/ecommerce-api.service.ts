import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Category, Customer, Order, Product } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class EcommerceApiService {
  private readonly apiUrl = 'http://localhost:8080/api';

  constructor(private readonly http: HttpClient) {}

  getCustomers(): Observable<Customer[]> {
    return this.http.get<Customer[]>(`${this.apiUrl}/customers`);
  }

  createCustomer(customer: Omit<Customer, 'id'>): Observable<string> {
    return this.http.post(`${this.apiUrl}/customers`, customer, { responseType: 'text' });
  }

  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.apiUrl}/categories`);
  }

  createCategory(category: Omit<Category, 'id'>): Observable<string> {
    return this.http.post(`${this.apiUrl}/categories`, category, { responseType: 'text' });
  }

  getProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.apiUrl}/products`);
  }

  createProduct(product: Omit<Product, 'id' | 'categoryName'>): Observable<string> {
    return this.http.post(`${this.apiUrl}/products`, product, { responseType: 'text' });
  }

  getOrders(): Observable<Order[]> {
    return this.http.get<Order[]>(`${this.apiUrl}/orders`);
  }

  createOrder(order: {
    customerId: string;
    deliveryDate: string;
    deliveryAddress: string;
    lines: { productId: string; quantity: number; unitPrice: number; discountPercent: number }[];
  }): Observable<string> {
    return this.http.post(`${this.apiUrl}/orders`, order, { responseType: 'text' });
  }
}

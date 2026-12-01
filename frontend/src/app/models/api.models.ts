export interface Customer {
  id: string;
  name: string;
  address: string;
  email: string;
  phone: string;
}

export interface Category {
  id: string;
  name: string;
  description: string;
}

export interface Product {
  id: string;
  categoryId: string;
  categoryName: string;
  name: string;
  price: number;
  stockQuantity: number;
  status: string;
}

export interface OrderLine {
  id: string;
  productId: string;
  quantity: number;
  unitPrice: number;
  discountPercent: number;
  lineTotal: number;
}

export interface Order {
  id: string;
  customerId: string;
  orderDate: string;
  deliveryDate: string;
  deliveryAddress: string;
  status: string;
  total: number;
  lines: OrderLine[];
}

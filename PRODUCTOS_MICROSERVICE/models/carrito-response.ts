import { CarritoItem } from './carrito-item';


export interface CarritoResponse { 
  items: Array<CarritoItem>;
  total: number;
}


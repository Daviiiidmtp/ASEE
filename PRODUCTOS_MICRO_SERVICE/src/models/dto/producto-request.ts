

export interface ProductoRequest { 
  nombre: string;
  descripcion: string;
  precio: number;
  imagen?: string | null;
  stock: number;
}


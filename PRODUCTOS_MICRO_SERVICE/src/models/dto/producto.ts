

export interface Producto { 
  /**
   * Identificador único del producto.
   */
  id_producto: string;
  /**
   * Nombre del producto.
   */
  nombre: string;
  /**
   * Descripción del producto.
   */
  descripcion: string;
  /**
   * Precio del producto.
   */
  precio: number;
  /**
   * Nombre o URL de la imagen del producto.
   */
  imagen?: string | null;
  /**
   * Unidades disponibles.
   */
  stock: number;
}


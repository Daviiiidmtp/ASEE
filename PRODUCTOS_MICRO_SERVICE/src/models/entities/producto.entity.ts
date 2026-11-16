import { Prop, Schema, SchemaFactory } from '@nestjs/mongoose';

/** Documento de la colección `productos` de MongoDB: así se guarda un producto. */
@Schema({ collection: 'productos', versionKey: false })
export class ProductoDB {
  /** Identificador del producto de cara a la API (p. ej. M001). No se puede repetir. */
  @Prop({ type: String, required: true, unique: true })
  id_producto: string;

  @Prop({ type: String, required: true })
  nombre: string;

  @Prop({ type: String, default: '' })
  descripcion: string;

  @Prop({ type: Number, required: true, min: 0 })
  precio: number;

  /** Nombre o URL de la imagen; null si el producto no tiene. */
  @Prop({ type: String, default: null })
  imagen: string | null;

  @Prop({ type: Number, required: true, min: 0 })
  stock: number;
}

export const ProductoSchema = SchemaFactory.createForClass(ProductoDB);

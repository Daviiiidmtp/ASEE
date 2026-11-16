import { Prop, Schema, SchemaFactory } from '@nestjs/mongoose';

/**
 * Documento de la colección `compras` de MongoDB: una compra realizada.
 * Guarda el nombre y el precio del momento, por si el producto cambia o se elimina después.
 */
@Schema({ collection: 'compras', versionKey: false })
export class CompraDB {
  /** Identificador del cliente en el microservicio de Usuario. */
  @Prop({ type: String, required: true, index: true })
  id_usuario: string;

  @Prop({ type: String, required: true })
  id_producto: string;

  @Prop({ type: String, required: true })
  nombre_producto: string;

  @Prop({ type: Number, required: true, min: 1 })
  cantidad: number;

  @Prop({ type: Number, required: true, min: 0 })
  precio_unitario: number;

  @Prop({ type: Number, required: true, min: 0 })
  total: number;

  @Prop({ type: Date, required: true })
  fecha: Date;
}

export const CompraSchema = SchemaFactory.createForClass(CompraDB);

import { Prop, Schema, SchemaFactory } from '@nestjs/mongoose';

/** Una línea del carrito: qué producto y cuántas unidades. */
@Schema({ _id: false })
export class ItemCarritoDB {
  @Prop({ type: String, required: true })
  id_producto: string;

  @Prop({ type: Number, required: true, min: 1 })
  cantidad: number;
}

const ItemCarritoSchema = SchemaFactory.createForClass(ItemCarritoDB);

/** Documento de la colección `carritos` de MongoDB: un carrito por cliente. */
@Schema({ collection: 'carritos', versionKey: false })
export class CarritoDB {
  /** Identificador del cliente en el microservicio de Usuario. */
  @Prop({ type: String, required: true, unique: true })
  id_usuario: string;

  @Prop({ type: [ItemCarritoSchema], default: [] })
  items: ItemCarritoDB[];
}

export const CarritoSchema = SchemaFactory.createForClass(CarritoDB);

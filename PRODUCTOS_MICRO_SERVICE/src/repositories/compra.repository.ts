import { Injectable } from '@nestjs/common';
import { InjectModel } from '@nestjs/mongoose';
import { Model } from 'mongoose';
import { CompraDB } from '../models/entities/compra.entity';

/** Único acceso a la colección `compras` de MongoDB. */
@Injectable()
export class CompraRepository {
  constructor(@InjectModel(CompraDB.name) private readonly compras: Model<CompraDB>) {}

  async registrar(compra: CompraDB): Promise<void> {
    await this.compras.create(compra);
  }
}

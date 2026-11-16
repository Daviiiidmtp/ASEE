import { Body, Controller, HttpCode, Post } from '@nestjs/common';
import { UsuarioRemoto } from '../clients/usuario.client';
import { CompraResponse } from '../models/dto';
import { RequiereRol } from '../security/requiere-rol.decorator';
import { UsuarioActual } from '../security/usuario-actual.decorator';
import { CompraService } from '../services/compra.service';

/** Compras de merchandising (etiqueta "Compras" de la especificación). Solo clientes. */
@Controller('merchandising')
export class ComprasController {
  constructor(private readonly compras: CompraService) {}

  @Post('comprar')
  @HttpCode(200) // La especificación pide 200 (NestJS responde 201 a los POST por defecto).
  @RequiereRol('cliente')
  realizarCompra(@UsuarioActual() cliente: UsuarioRemoto, @Body() cuerpo: unknown): Promise<CompraResponse> {
    return this.compras.comprar(cliente, cuerpo);
  }
}

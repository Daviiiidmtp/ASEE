import { Body, Controller, Delete, Get, HttpCode, Param, Post, Put } from '@nestjs/common';
import { UsuarioRemoto } from '../clients/usuario.client';
import { CarritoResponse } from '../models/dto';
import { RequiereRol } from '../security/requiere-rol.decorator';
import { UsuarioActual } from '../security/usuario-actual.decorator';
import { CarritoService } from '../services/carrito.service';

/** Carrito del cliente autenticado (etiqueta "Carrito" de la especificación). Solo clientes. */
@Controller('carrito')
@RequiereRol('cliente')
export class CarritoController {
  constructor(private readonly carrito: CarritoService) {}

  @Get()
  obtenerCarrito(@UsuarioActual() usuario: UsuarioRemoto): Promise<CarritoResponse> {
    return this.carrito.obtener(usuario.id);
  }

  @Post('items')
  @HttpCode(200) // La especificación pide 200 (NestJS responde 201 a los POST por defecto).
  anadirProductoCarrito(@UsuarioActual() usuario: UsuarioRemoto, @Body() cuerpo: unknown): Promise<CarritoResponse> {
    return this.carrito.añadir(usuario.id, cuerpo);
  }

  @Put('items/:id_producto')
  actualizarCantidadCarrito(
    @UsuarioActual() usuario: UsuarioRemoto,
    @Param('id_producto') idProducto: string,
    @Body() cuerpo: unknown,
  ): Promise<CarritoResponse> {
    return this.carrito.actualizarCantidad(usuario.id, idProducto, cuerpo);
  }

  @Delete('items/:id_producto')
  eliminarProductoCarrito(
    @UsuarioActual() usuario: UsuarioRemoto,
    @Param('id_producto') idProducto: string,
  ): Promise<CarritoResponse> {
    return this.carrito.quitar(usuario.id, idProducto);
  }
}

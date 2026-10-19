import { Body, Controller, DefaultValuePipe, Post, Param, ParseIntPipe, ParseFloatPipe, Query, Req } from '@nestjs/common';
import { Observable } from 'rxjs';
import { Cookies, Headers } from '../decorators';
import { ComprasApi } from '../api';
import { CompraRequest, CompraResponse,  } from '../models';

@Controller()
export class ComprasApiController {
  constructor(private readonly comprasApi: ComprasApi) {}

  @Post('/merchandising/comprar')
  realizarCompra(@Body() compraRequest: CompraRequest, @Req() request: Request): CompraResponse | Promise<CompraResponse> | Observable<CompraResponse> {
    return this.comprasApi.realizarCompra(compraRequest, request);
  }

} 
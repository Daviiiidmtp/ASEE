import { Injectable } from '@nestjs/common';
import { Observable } from 'rxjs';
import { CompraRequest, CompraResponse,  } from '../models';


@Injectable()
export abstract class ComprasApi {

  abstract realizarCompra(compraRequest: CompraRequest,  request: Request): CompraResponse | Promise<CompraResponse> | Observable<CompraResponse>;

} 
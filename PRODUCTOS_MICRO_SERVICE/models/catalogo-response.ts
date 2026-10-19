import { Producto } from './producto';


export interface CatalogoResponse { 
  status: string;
  data: Array<Producto>;
}


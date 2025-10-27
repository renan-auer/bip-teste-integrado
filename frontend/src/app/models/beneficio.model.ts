export interface Beneficio {
  id?: number;
  nome: string;
  descricao?: string;
  saldo: number;
  dataCriacao?: string;
  dataAtualizacao?: string;
}

export interface Transferencia {
  origemId: number;
  destinoId: number;
  valor: number;
}

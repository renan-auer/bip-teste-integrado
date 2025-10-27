import { Component, OnInit } from '@angular/core';
import { BeneficioService } from '../../services/beneficio.service';
import { Beneficio, Transferencia } from '../../models/beneficio.model';

@Component({
  selector: 'app-transferencia',
  templateUrl: './transferencia.component.html',
  styleUrls: ['./transferencia.component.css']
})
export class TransferenciaComponent implements OnInit {
  beneficios: Beneficio[] = [];
  transferencia: Transferencia = {
    origemId: 0,
    destinoId: 0,
    valor: 0
  };

  loading = false;
  success = false;
  error: string | null = null;

  constructor(private beneficioService: BeneficioService) { }

  ngOnInit(): void {
    this.carregarBeneficios();
  }

  carregarBeneficios(): void {
    this.beneficioService.listarTodos().subscribe({
      next: (data) => {
        this.beneficios = data;
      },
      error: (err) => {
        this.error = 'Erro ao carregar benefícios: ' + err.message;
      }
    });
  }

  onSubmit(): void {
    if (!this.validarFormulario()) {
      return;
    }

    this.loading = true;
    this.error = null;
    this.success = false;

    this.beneficioService.transferir(this.transferencia).subscribe({
      next: () => {
        this.success = true;
        this.loading = false;
        this.carregarBeneficios();
        this.limparFormulario();
        setTimeout(() => this.success = false, 3000);
      },
      error: (err) => {
        this.error = err.message;
        this.loading = false;
      }
    });
  }

  validarFormulario(): boolean {
    if (this.transferencia.origemId === 0) {
      this.error = 'Selecione o benefício de origem';
      return false;
    }

    if (this.transferencia.destinoId === 0) {
      this.error = 'Selecione o benefício de destino';
      return false;
    }

    if (this.transferencia.origemId === this.transferencia.destinoId) {
      this.error = 'Origem e destino não podem ser iguais';
      return false;
    }

    if (this.transferencia.valor <= 0) {
      this.error = 'Valor deve ser maior que zero';
      return false;
    }

    return true;
  }

  limparFormulario(): void {
    this.transferencia = {
      origemId: 0,
      destinoId: 0,
      valor: 0
    };
  }

  getSaldoBeneficio(id: number): number {
    const beneficio = this.beneficios.find(b => b.id === id);
    return beneficio?.saldo || 0;
  }

  formatarMoeda(valor: number): string {
    return new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(valor);
  }
}

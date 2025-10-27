import { Component, OnInit } from '@angular/core';
import { BeneficioService } from '../../services/beneficio.service';
import { Beneficio } from '../../models/beneficio.model';

@Component({
  selector: 'app-beneficio-list',
  templateUrl: './beneficio-list.component.html',
  styleUrls: ['./beneficio-list.component.css']
})
export class BeneficioListComponent implements OnInit {
  beneficios: Beneficio[] = [];
  loading = false;
  error: string | null = null;
  beneficioParaEditar: Beneficio | null = null;

  constructor(private beneficioService: BeneficioService) { }

  ngOnInit(): void {
    this.carregarBeneficios();
  }

  carregarBeneficios(): void {
    this.loading = true;
    this.error = null;
    
    this.beneficioService.listarTodos().subscribe({
      next: (data) => {
        this.beneficios = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = err.message;
        this.loading = false;
      }
    });
  }

  editarBeneficio(beneficio: Beneficio): void {
    this.beneficioParaEditar = { ...beneficio };
  }

  cancelarEdicao(): void {
    this.beneficioParaEditar = null;
  }

  salvarEdicao(): void {
    if (this.beneficioParaEditar && this.beneficioParaEditar.id) {
      this.beneficioService.atualizar(this.beneficioParaEditar.id, this.beneficioParaEditar)
        .subscribe({
          next: () => {
            this.carregarBeneficios();
            this.beneficioParaEditar = null;
            alert('Benefício atualizado com sucesso!');
          },
          error: (err) => {
            alert('Erro ao atualizar: ' + err.message);
          }
        });
    }
  }

  deletarBeneficio(id: number): void {
    if (confirm('Tem certeza que deseja deletar este benefício?')) {
      this.beneficioService.deletar(id).subscribe({
        next: () => {
          this.carregarBeneficios();
          alert('Benefício deletado com sucesso!');
        },
        error: (err) => {
          alert('Erro ao deletar: ' + err.message);
        }
      });
    }
  }

  formatarMoeda(valor: number): string {
    return new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(valor);
  }

  formatarData(data: string): string {
    return new Date(data).toLocaleString('pt-BR');
  }
}

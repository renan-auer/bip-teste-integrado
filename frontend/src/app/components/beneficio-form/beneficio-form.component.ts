import { Component } from '@angular/core';
import { BeneficioService } from '../../services/beneficio.service';
import { Beneficio } from '../../models/beneficio.model';

@Component({
  selector: 'app-beneficio-form',
  templateUrl: './beneficio-form.component.html',
  styleUrls: ['./beneficio-form.component.css']
})
export class BeneficioFormComponent {
  beneficio: Beneficio = {
    nome: '',
    descricao: '',
    saldo: 0
  };

  loading = false;
  success = false;
  error: string | null = null;

  constructor(private beneficioService: BeneficioService) { }

  onSubmit(): void {
    if (!this.validarFormulario()) {
      return;
    }

    this.loading = true;
    this.error = null;
    this.success = false;

    this.beneficioService.criar(this.beneficio).subscribe({
      next: (response) => {
        this.success = true;
        this.loading = false;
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
    if (!this.beneficio.nome || this.beneficio.nome.trim().length < 3) {
      this.error = 'Nome deve ter no mínimo 3 caracteres';
      return false;
    }

    if (this.beneficio.saldo < 0) {
      this.error = 'Saldo não pode ser negativo';
      return false;
    }

    return true;
  }

  limparFormulario(): void {
    this.beneficio = {
      nome: '',
      descricao: '',
      saldo: 0
    };
  }
}

import { Component, Input } from '@angular/core';
import { ModalService } from '../../services/modal.service';
import { NgClass } from '@angular/common';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-dropdown',
  standalone: true,
  imports: [NgClass],
  templateUrl: './dropdown.component.html',
})
export class DropdownComponent {
  @Input() tipoPerfilModal: string = '';
  isVisible: boolean = false;

  constructor(public modalService: ModalService, private readonly authService: AuthService){
    
  }

  abrir(){
    this.isVisible = !this.isVisible;
  }

  Logout(): void {
    this.authService.logout();
  }

}

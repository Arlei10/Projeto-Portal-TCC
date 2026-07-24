import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AuthService } from '../../auth/auth.service';

@Component({
  selector: 'app-login-form',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './login-form.component.html',
  styles: []
})
export class LoginFormComponent {
  errorMessage: string | null = null;

  constructor(
    private readonly authService: AuthService,
    private readonly router: Router,
  ) {}

  ngOnInit(): void {
    if (this.authService.isAuthenticated()) {
      void this.router.navigate(['/auth/callback']);
    } else if (this.authService.hasInitializationFailed()) {
      this.errorMessage = 'O servidor de identidade não está disponível.';
    }
  }

  dismissToast(): void {
    this.errorMessage = null;
  }

  async onSubmit(): Promise<void> {
    await this.authService.login();
    if (this.authService.hasInitializationFailed()) {
      this.errorMessage = 'O servidor de identidade não está disponível.';
    }
  }
}

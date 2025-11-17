import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { AuthService } from 'src/app/core/services/auth-service';

interface Credentials {
  email: string;
  password: string;
}

@Component({
  selector: 'app-login-boxed',
  templateUrl: './login-boxed.component.html',
  styleUrls: ['./login-boxed.component.scss']
})
export class LoginBoxedComponent {
  // Form state
  credentials: Credentials = { email: '', password: '' };
  focused = { email: false, password: false };
  showPassword = false;
  rememberMe = false;
  isLoading = false;

  constructor(
    private authService: AuthService,
    private router: Router,
    private toastr: ToastrService
  ) {}

  // Input interactions
  onFocus(field: 'email' | 'password'): void {
    this.focused[field] = true;
  }

  onBlur(field: 'email' | 'password'): void {
    this.focused[field] = false;
  }

  togglePassword(): void {
    this.showPassword = !this.showPassword;
  }

  // Login logic
  connect(): void {
    if (!this.credentials.email || !this.credentials.password) {
      this.toastr.error('Veuillez remplir tous les champs');
      return;
    }

    this.isLoading = true;

    this.authService.Auth(this.credentials).subscribe({
      next: (response) => {
        if (response.code === '200' && response.token && response.refreshToken) {
          // Sauvegarde des tokens
          this.authService.saveTokens(response.token, response.refreshToken);

          // Récupération du rôle
          const user = this.authService.getUserDetails();
          const role = user?.role;

          // Notification
          this.toastr.success('Connexion réussie !');

          // Redirection selon rôle
          if (role === 'ADMIN') {
            this.router.navigate(['/postes']);
          } else if (role === 'CANDIDATE') {
            this.router.navigate(['/profile']);
          } else {
            this.toastr.warning('Rôle inconnu, redirection par défaut');
            this.router.navigate(['/dashboard']);
          }
        } else {
          this.toastr.error('Identifiants incorrects');
        }
      },
      error: (err) => {
        console.error('Login error:', err);
        this.toastr.error('Échec de connexion. Vérifiez votre réseau.');
      },
      complete: () => {
        this.isLoading = false;
      }
    });
  }
}
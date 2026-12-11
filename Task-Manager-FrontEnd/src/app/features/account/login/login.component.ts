import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import {
  NonNullableFormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthApiService } from '../../../shared/services/auth/auth-api.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, RouterModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss',
})
export class LoginComponent {
  private readonly authApi = inject(AuthApiService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly showPassword = signal(false);
  readonly submitting = signal(false);
  readonly submitError = signal<string | null>(null);

  readonly loginForm = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
    remember: [true],
  });

  showError(controlName: 'email' | 'password'): boolean {
    const control = this.loginForm.controls[controlName];
    return control.invalid && (control.touched || control.dirty);
  }

  togglePassword(): void {
    this.showPassword.update((visible) => !visible);
  }

  login(): void {
    this.submitError.set(null);

    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    if (this.submitting()) {
      return;
    }

    this.submitting.set(true);
    const { email, password, remember } = this.loginForm.getRawValue();

    this.authApi.login({ email, password }, remember).subscribe({
      next: () => {
        this.submitting.set(false);
        void this.router.navigateByUrl('/boards');
      },
      error: (error: unknown) => {
        this.submitting.set(false);
        this.submitError.set(this.readError(error));
      },
    });
  }

  private readError(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      const body = error.error as { message?: string; error?: string } | null;
      if (body?.message) {
        return body.message;
      }
      if (body?.error) {
        return body.error;
      }
      if (error.status === 0) {
        return 'Unable to reach the server. Please try again.';
      }
      if (error.status === 401) {
        return 'Invalid email or password.';
      }
    }
    return 'Something went wrong. Please try again.';
  }
}

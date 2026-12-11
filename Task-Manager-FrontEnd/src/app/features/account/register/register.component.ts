import { Component, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import {
  AbstractControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthApiService } from '../../../shared/services/auth/auth-api.service';

const STRENGTH_LABELS = ['WEAK', 'FAIR', 'GOOD', 'STRONG'];
const STRENGTH_TONES = ['weak', 'fair', 'good', 'strong'];

const strongPasswordValidator: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const value = (control.value as string | null) ?? '';
  if (!value) {
    return null;
  }
  const hasLetter = /[A-Za-z]/.test(value);
  const hasDigit = /\d/.test(value);
  return value.length >= 8 && hasLetter && hasDigit ? null : { weakPassword: true };
};

const passwordsMatchValidator: ValidatorFn = (group: AbstractControl): ValidationErrors | null => {
  const password = group.get('password')?.value as string | null;
  const confirmPassword = group.get('confirmPassword')?.value as string | null;
  if (!password || !confirmPassword) {
    return null;
  }
  return password === confirmPassword ? null : { passwordsMismatch: true };
};

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [ReactiveFormsModule, RouterModule],
  templateUrl: './register.component.html',
  styleUrl: './register.component.scss',
})
export class RegisterComponent {
  private readonly authApi = inject(AuthApiService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly showPassword = signal(false);
  readonly showConfirmPassword = signal(false);
  readonly submitting = signal(false);
  readonly submitError = signal<string | null>(null);

  readonly strengthBars = [1, 2, 3, 4];

  readonly registerForm = this.fb.group(
    {
      firstName: ['', [Validators.required, Validators.maxLength(100)]],
      lastName: ['', [Validators.required, Validators.maxLength(100)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(100)]],
      password: [
        '',
        [
          Validators.required,
          Validators.minLength(8),
          Validators.maxLength(200),
          strongPasswordValidator,
        ],
      ],
      confirmPassword: ['', [Validators.required]],
      terms: [false, [Validators.requiredTrue]],
    },
    { validators: passwordsMatchValidator }
  );

  get confirmPassword() {
    return this.registerForm.controls.confirmPassword;
  }

  get passwordsMatch(): boolean {
    const password = this.registerForm.controls.password.value;
    return password.length > 0 && password === this.confirmPassword.value;
  }

  showError(controlName: string): boolean {
    const control = this.registerForm.get(controlName);
    return control !== null && control.invalid && (control.touched || control.dirty);
  }

  togglePassword(): void {
    this.showPassword.update((visible) => !visible);
  }

  toggleConfirmPassword(): void {
    this.showConfirmPassword.update((visible) => !visible);
  }

  strengthScore(): number {
    const value = this.registerForm.controls.password.value;
    if (value.length === 0) {
      return 0;
    }
    let score = 0;
    if (value.length >= 8) {
      score += 1;
    }
    if (/[A-Z]/.test(value) && /[a-z]/.test(value)) {
      score += 1;
    }
    if (/\d/.test(value)) {
      score += 1;
    }
    if (/[^A-Za-z0-9]/.test(value)) {
      score += 1;
    }
    return Math.max(1, score);
  }

  strengthLabel(): string {
    const score = this.strengthScore();
    return score === 0 ? '' : STRENGTH_LABELS[score - 1];
  }

  barClass(index: number): string {
    return index <= this.strengthScore()
      ? `strength__bar strength__bar--${this.strengthTone()}`
      : 'strength__bar';
  }

  strengthLabelClass(): string {
    const label = this.strengthLabel();
    return label
      ? `strength__label strength__label--${this.strengthTone()}`
      : 'strength__label';
  }

  register(): void {
    if (this.submitting()) {
      return;
    }
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    this.submitError.set(null);
    this.submitting.set(true);

    const { firstName, lastName, email, password } = this.registerForm.getRawValue();

    this.authApi
      .register({ firstName, lastName, email, password })
      .subscribe({
        next: () => {
          this.submitting.set(false);
          this.router.navigateByUrl('/boards');
        },
        error: (error: unknown) => {
          this.submitting.set(false);
          this.submitError.set(this.readError(error));
        },
      });
  }

  private strengthTone(): string {
    return STRENGTH_TONES[this.strengthScore() - 1] ?? 'weak';
  }

  private readError(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      const body = error.error as { message?: string; error?: string } | null;
      return (
        body?.message ??
        body?.error ??
        'Unable to create your account. Please try again.'
      );
    }
    return 'Unable to create your account. Please try again.';
  }
}

import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { AuthService } from './auth/auth.service';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  auth = inject(AuthService);
  private http = inject(HttpClient);

  protected readonly title = signal('frontend-practice');

  apiResponse = signal<string>('Press button to test API');

  sendRefund() {
    this.http
      .post(
        'http://localhost:8080/refunds',
        { eventId: 1, amount: 100.0 },
        { responseType: 'text' }
      )
      .subscribe({
        next: (res) => this.apiResponse.set(`200 OK: ${res}`),
        error: (err) => this.apiResponse.set(`Error ${err.status}: ${err.message}`),
      });
  }

  checkAdmin() {
    this.http
      .get('http://localhost:8080/admin/ping', { responseType: 'text' })
      .subscribe({
        next: (res) => this.apiResponse.set(`200 OK: ${res}`),
        error: (err) => this.apiResponse.set(`Error ${err.status}: ${err.statusText}`),
      });
  }
}

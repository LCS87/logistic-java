import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { PingService } from './core/ping.service';

type BackendStatus = 'unknown' | 'checking' | 'online' | 'offline';

@Component({
  imports: [RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {
  private readonly pingService = inject(PingService);

  protected readonly title = signal('Logistic MVP');
  protected readonly backendStatus = signal<BackendStatus>('unknown');
  protected readonly databaseStatus = signal('-');

  protected checkBackend(): void {
    this.backendStatus.set('checking');
    this.pingService.ping().subscribe({
      next: (response) => {
        this.backendStatus.set('online');
        this.databaseStatus.set(response.database);
      },
      error: () => {
        this.backendStatus.set('offline');
        this.databaseStatus.set('-');
      },
    });
  }
}

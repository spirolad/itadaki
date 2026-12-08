import { HttpErrorResponse } from '@angular/common/http';
import {
  ChangeDetectionStrategy,
  Component,
  OnDestroy,
  inject,
  signal,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FoodAnalysisResponse } from '../models/food-analysis-response';
import { FoodAnalysisService } from '../services/food-analysis.service';

@Component({
  selector: 'app-food-analysis',
  imports: [CommonModule],
  templateUrl: './food-analysis.component.html',
  styleUrl: './food-analysis.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FoodAnalysisComponent implements OnDestroy {
  private readonly foodAnalysisService = inject(FoodAnalysisService);
  private readonly maxImageSizeBytes = 10 * 1024 * 1024;
  private readonly supportedTypes = new Set([
    'image/jpeg',
    'image/png',
    'image/webp',
  ]);

  readonly selectedFile = signal<File | null>(null);
  readonly previewUrl = signal<string | null>(null);
  readonly result = signal<FoodAnalysisResponse | null>(null);
  readonly isLoading = signal(false);
  readonly isDragging = signal(false);
  readonly errorMessage = signal<string | null>(null);

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    input.value = '';

    if (file) {
      this.selectFile(file);
    }
  }

  onDragOver(event: DragEvent): void {
    event.preventDefault();
    this.isDragging.set(true);
  }

  onDragLeave(event: DragEvent): void {
    event.preventDefault();
    this.isDragging.set(false);
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    this.isDragging.set(false);
    const file = event.dataTransfer?.files[0];

    if (file) {
      this.selectFile(file);
    }
  }

  removeImage(): void {
    this.releasePreviewUrl();
    this.selectedFile.set(null);
    this.result.set(null);
    this.errorMessage.set(null);
  }

  analyze(): void {
    const image = this.selectedFile();
    if (!image || this.isLoading()) {
      return;
    }

    this.isLoading.set(true);
    this.errorMessage.set(null);
    this.result.set(null);

    this.foodAnalysisService.analyze(image).subscribe({
      next: (response) => {
        this.result.set(response);
        this.isLoading.set(false);
      },
      error: (error: unknown) => {
        this.errorMessage.set(this.getErrorMessage(error));
        this.isLoading.set(false);
      },
    });
  }

  ngOnDestroy(): void {
    this.releasePreviewUrl();
  }

  private selectFile(file: File): void {
    this.errorMessage.set(null);
    this.result.set(null);
    this.releasePreviewUrl();
    this.selectedFile.set(null);

    if (!this.supportedTypes.has(file.type.toLowerCase())) {
      this.errorMessage.set('Choisissez une image JPEG, PNG ou WebP.');
      return;
    }

    if (file.size === 0) {
      this.errorMessage.set('Ce fichier est vide. Choisissez une autre image.');
      return;
    }

    if (file.size > this.maxImageSizeBytes) {
      this.errorMessage.set('L’image doit peser 10 Mo ou moins.');
      return;
    }

    this.selectedFile.set(file);
    this.previewUrl.set(URL.createObjectURL(file));
  }

  private releasePreviewUrl(): void {
    const currentUrl = this.previewUrl();
    if (currentUrl) {
      URL.revokeObjectURL(currentUrl);
      this.previewUrl.set(null);
    }
  }

  private getErrorMessage(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      if (typeof error.error?.message === 'string') {
        return error.error.message;
      }

      if (error.status === 0) {
        return 'Impossible de joindre le serveur. Vérifiez que l’API est démarrée.';
      }
    }

    return 'L’analyse n’a pas abouti. Réessayez dans un instant.';
  }
}

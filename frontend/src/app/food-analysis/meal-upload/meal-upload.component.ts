import { CommonModule } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  Output,
  SimpleChanges,
  signal,
} from '@angular/core';
import { MealGoal, MEAL_GOALS } from '../../models/meal-goal';

@Component({
  selector: 'app-meal-upload',
  imports: [CommonModule],
  templateUrl: './meal-upload.component.html',
  styleUrl: './meal-upload.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MealUploadComponent implements OnChanges, OnDestroy {
  @Input() isLoading = false;
  @Input() apiError: string | null = null;
  @Input() historicalPreviewUrl: string | null = null;
  @Output() selectionStarted = new EventEmitter<void>();
  @Output() imageRemoved = new EventEmitter<void>();
  @Output() analyzeRequested = new EventEmitter<{ image: File; goal: MealGoal }>();

  readonly mealGoals = MEAL_GOALS;
  readonly selectedFile = signal<File | null>(null);
  readonly previewUrl = signal<string | null>(null);
  readonly selectedGoal = signal<MealGoal>('BALANCED_EATING');
  readonly isDragging = signal(false);
  readonly errorMessage = signal<string | null>(null);
  private readonly maxImageSizeBytes = 10 * 1024 * 1024;
  private readonly supportedTypes = new Set(['image/jpeg', 'image/png', 'image/webp']);
  private previewObjectUrl: string | null = null;

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['historicalPreviewUrl']?.currentValue) {
      this.clearFileSelection();
    }
  }

  ngOnDestroy(): void {
    this.releasePreviewUrl();
  }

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
    this.clearFileSelection();
    this.errorMessage.set(null);
    this.imageRemoved.emit();
  }

  updateSelectedGoal(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    if (this.mealGoals.some((goal) => goal.value === value)) {
      this.selectedGoal.set(value as MealGoal);
    }
  }

  selectedGoalDescription(): string {
    return this.mealGoals.find((goal) => goal.value === this.selectedGoal())?.description ?? '';
  }

  analyze(): void {
    const image = this.selectedFile();
    if (image && !this.isLoading) {
      this.analyzeRequested.emit({ image, goal: this.selectedGoal() });
    }
  }

  private selectFile(file: File): void {
    this.selectionStarted.emit();
    this.clearFileSelection();
    this.errorMessage.set(null);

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
    this.previewObjectUrl = URL.createObjectURL(file);
    this.previewUrl.set(this.previewObjectUrl);
  }

  private clearFileSelection(): void {
    this.releasePreviewUrl();
    this.selectedFile.set(null);
  }

  private releasePreviewUrl(): void {
    if (this.previewObjectUrl) {
      URL.revokeObjectURL(this.previewObjectUrl);
      this.previewObjectUrl = null;
    }
    this.previewUrl.set(null);
  }
}

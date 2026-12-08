import { Component } from '@angular/core';
import { FoodAnalysisComponent } from './food-analysis/food-analysis.component';

@Component({
  selector: 'app-root',
  imports: [FoodAnalysisComponent],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {}

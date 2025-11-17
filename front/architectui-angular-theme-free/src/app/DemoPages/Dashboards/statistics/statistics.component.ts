// src/app/statistics/statistics.component.ts
import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';

interface StatsFilter {
  postIds?: string[];
  fromDate?: string;
  toDate?: string;
  statuses?: string[];
  levels?: string[];
}

interface CandidateStats {
  candidateId: string;
  fullName: string;
  email: string;
  postTitle: string;
  status: string;
  quizScore: number;
  totalQuizScore: number;
  quizPercentage: number;
  atsScore: number;
  durationSeconds: number;
  targetAchievement: number;
  currentStage: string;
  points: number;
  appliedAt: string;
  interviewAt: string;
  cvValidated: boolean;
  skills: string[];
}

interface JobStats {
  postId: string;
  title: string;
  contractType: string;
  totalApplicants: number;
  accepted: number;
  rejected: number;
  acceptanceRate: number;
  avgQuizPercentage: number;
  avgAtsScore: number;
  avgTimeToHireDays: number;
  openPositions: number;
}

interface FunnelStats {
  stage: string;
  count: number;
  percentageFromPrevious: number;
  percentageFromTotal: number;
}

interface ScoreDistribution {
  range: string;
  quizCount: number;
  atsCount: number;
  acceptedCount: number;
}

@Component({
  selector: 'app-statistics',
  templateUrl: './statistics.component.html',
  styleUrls: ['./statistics.component.scss']
})
export class StatisticsComponent implements OnInit {
  baseUrl = 'http://localhost:8989/api/stats';

  kpis = { total: 0, accepted: 0, rejected: 0, acceptanceRate: 0 };
  funnelData: FunnelStats[] = [];
  distributionData: ScoreDistribution[] = [];
  jobStats: JobStats[] = [];
  candidates: CandidateStats[] = [];

  // Chart.js configs


  constructor(private http: HttpClient) {}

  ngOnInit() {
  }



  loadKPIs() {
    this.http.get<any>(`${this.baseUrl}/kpis`).subscribe(data => {
      this.kpis = data;
    });
  }




  }

  



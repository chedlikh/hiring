import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef } from '@angular/core';
import { NgbModal, NgbDateStruct, NgbTimeStruct } from '@ng-bootstrap/ng-bootstrap';
import { Candidature } from 'src/app/core/models/candidature.model';
import { CandidatureService } from 'src/app/core/services/candidature.service';
import { PostService } from 'src/app/core/services/post.service';
import { finalize } from 'rxjs/operators';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

interface PostWithCandidates {
  postId: string;
  postName: string;
  candidates: Candidature[];
}

@Component({
  selector: 'app-result-table-candidat',
  templateUrl: './result-table-candidat.component.html',
  styleUrls: ['./result-table-candidat.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ResultTableCandidatComponent implements OnInit {
  postsWithCandidates: PostWithCandidates[] = [];
  loading = false;
  errorMsg?: string;

  // Modal
  selectedCandidat?: Candidature;
  interviewDate?: NgbDateStruct;
  interviewTime?: NgbTimeStruct;
  minDate!: NgbDateStruct;

  private postNameCache = new Map<string, string>();

  constructor(
    private modalService: NgbModal,
    private candService: CandidatureService,
    private postService: PostService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.setMinDate();
    this.loadAllPostsCandidates();
  }

  private setMinDate(): void {
    const today = new Date();
    this.minDate = {
      year: today.getFullYear(),
      month: today.getMonth() + 1,
      day: today.getDate()
    };
  }

  isWeekend(date: NgbDateStruct): boolean {
    const d = new Date(date.year, date.month - 1, date.day);
    return d.getDay() === 0 || d.getDay() === 6;
  }

  // ==================================================================
  // LOAD ALL POSTS + CANDIDATES + POST NAMES
  // ==================================================================
  loadAllPostsCandidates(): void {
    this.loading = true;
    this.errorMsg = undefined;
    this.postsWithCandidates = [];

    this.candService.getAllByPosts()
      .pipe(finalize(() => {
        this.loading = false;
        this.cdr.markForCheck();
      }))
      .subscribe({
        next: (data) => {
          const entries = Object.entries(data);
          if (entries.length === 0) {
            this.cdr.markForCheck();
            return;
          }

          const postIds = entries.map(([id]) => id);

          const postRequests = postIds.map(id =>
            this.postService.getPostById(id).pipe(
              catchError(err => {
                console.warn(`Failed to load post ${id}:`, err);
                return of({ id, name: 'Unknown Post', title: 'Unknown' });
              })
            )
          );

          forkJoin(postRequests).subscribe({
            next: (posts) => {
              posts.forEach(post => {
                const name = post.name || post.title || 'Untitled Post';
                this.postNameCache.set(post.id, name);
              });

              this.postsWithCandidates = entries.map(([postId, candidates]) => {
                const name = this.postNameCache.get(postId) || 'Loading...';
                console.log(`Post ${postId} → "${name}"`); // DEBUG
                return { postId, postName: name, candidates };
              });

              this.cdr.markForCheck();
            },
            error: (err) => {
              this.errorMsg = 'Failed to load post names.';
              console.error(err);
              this.cdr.markForCheck();
            }
          });
        },
        error: (err) => {
          this.errorMsg = err.message || 'Failed to load candidates';
          console.error(err);
          this.cdr.markForCheck();
        }
      });
  }

  // ==================================================================
  // MODAL & ACTIONS
  // ==================================================================
  openAcceptModal(content: any, cand: Candidature) {
    this.selectedCandidat = cand;
    this.interviewDate = undefined;
    this.interviewTime = undefined;
    this.modalService.open(content, { ariaLabelledBy: 'acceptModalLabel', size: 'md' });
  }

  confirmAccept() {
    if (!this.selectedCandidat || !this.interviewDate || !this.interviewTime) return;

    const isoDateTime = this.buildIsoDateTime(this.interviewDate, this.interviewTime);

    this.candService.accept(this.selectedCandidat.id, isoDateTime).subscribe({
      next: (updated) => {
        this.updateLocalList(updated);
        this.modalService.dismissAll();
        this.cdr.markForCheck();
      },
      error: (err) => {
        alert(`Error: ${err.message}`);
        this.cdr.markForCheck();
      }
    });
  }

  reject(cand: Candidature) {
    if (!confirm(`Reject ${cand.user.firstName} ${cand.user.lastName}?`)) return;

    this.candService.reject(cand.id).subscribe({
      next: (updated) => {
        this.updateLocalList(updated);
        this.cdr.markForCheck();
      },
      error: (err) => {
        alert(`Error: ${err.message}`);
        this.cdr.markForCheck();
      }
    });
  }

  private updateLocalList(updated: Candidature) {
    this.postsWithCandidates.forEach(post => {
      const idx = post.candidates.findIndex(c => c.id === updated.id);
      if (idx > -1) post.candidates[idx] = updated;
    });
    this.cdr.markForCheck();
  }

  private buildIsoDateTime(date: NgbDateStruct, time: NgbTimeStruct): string {
    const d = new Date(date.year, date.month - 1, date.day, time.hour, time.minute, 0);
    return d.toISOString();
  }
}
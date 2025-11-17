import { Component, OnInit } from '@angular/core';
import { PostService, AtsMatchResult } from 'src/app/core/services/post.service';
import { NewPosteComponent } from '../new-poste/new-poste.component';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { Router } from '@angular/router';

@Component({
  selector: 'app-liste-poste',
  templateUrl: './liste-poste.component.html',
  styleUrls: ['./liste-poste.component.scss']
})
export class ListePosteComponent implements OnInit {
  heading = 'RGI Tunis';
  subheading = 'We\'re Hiring! Come And Join Us To Build Your Dream.';
  icon = 'pe-7s-plane icon-gradient bg-tempting-azure';
  posts: any[] = [];

  constructor(
    private postService: PostService,
    private modalService: NgbModal,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadPosts();
  }

  deletePost(id: string): void {
    if (confirm('Are you sure you want to delete this post?')) {
      this.postService.deletePost(id).subscribe(
        () => {
          this.posts = this.posts.filter((post) => post.id !== id);
        },
        (error) => {
          console.error('Error during deletion:', error);
        }
      );
    }
  }

  loadPosts(): void {
    this.postService.getAllPosts().subscribe(
      (data) => {
        this.posts = data;
      },
      (error) => {
        console.error('Error loading posts:', error);
      }
    );
  }

  openCreatePostModal(): void {
    const modalRef = this.modalService.open(NewPosteComponent, { size: 'lg', backdrop: 'static' });
    modalRef.result.then(
      (result) => {
        if (result) {
          this.loadPosts(); // Reload posts after creation
        }
      },
      () => {
        console.log('Modal closed.');
      }
    );
  }

  openDetail(idPost: string): void {
    this.router.navigateByUrl('/detaille-poste/' + idPost);
  }

  openUpdatePostModal(post: any): void {
    const modalRef = this.modalService.open(NewPosteComponent, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.post = post; // Pass post data to the modal component
    modalRef.result.then(
      (result) => {
        if (result) {
          this.loadPosts(); // Reload posts after update
        }
      },
      () => {
        console.log('Modal closed.');
      }
    );
  }

  runAts(postId: string): void {
    this.postService.compareCvsToPostByPostId(postId).subscribe(
      (results: AtsMatchResult[]) => {
        if (results.length === 0) {
          alert('No ATS results found for this post.');
          return;
        }
        const resultMessage = results
          .map((result) => `Candidate: ${result.candidateName}, Match Score: ${result.matchScore.toFixed(2)}%`)
          .join('\n');
        alert(`ATS Results for Post ID ${postId}:\n\n${resultMessage}`);
      },
      (error) => {
        console.error('Error running ATS for post:', postId, error);
        alert('Failed to run ATS comparison. Please try again later.');
      }
    );
  }
}
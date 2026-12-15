import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IDonVi } from '../don-vi.model';
import { DonViService } from '../service/don-vi.service';

import { DonViFormGroup, DonViFormService } from './don-vi-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-don-vi-update',
  templateUrl: './don-vi-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class DonViUpdate implements OnInit {
  readonly isSaving = signal(false);
  donVi: IDonVi | null = null;

  donVisSharedCollection = signal<IDonVi[]>([]);

  protected donViService = inject(DonViService);
  protected donViFormService = inject(DonViFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: DonViFormGroup = this.donViFormService.createDonViFormGroup();

  compareDonVi = (o1: IDonVi | null, o2: IDonVi | null): boolean => this.donViService.compareDonVi(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ donVi }) => {
      this.donVi = donVi;
      if (donVi) {
        this.updateForm(donVi);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const donVi = this.donViFormService.getDonVi(this.editForm);
    if (donVi.id === null) {
      this.subscribeToSaveResponse(this.donViService.create(donVi));
    } else {
      this.subscribeToSaveResponse(this.donViService.update(donVi));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IDonVi | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving.set(false);
  }

  protected updateForm(donVi: IDonVi): void {
    this.donVi = donVi;
    this.donViFormService.resetForm(this.editForm, donVi);

    this.donVisSharedCollection.update(donVis => this.donViService.addDonViToCollectionIfMissing<IDonVi>(donVis, donVi.parent));
  }

  protected loadRelationshipsOptions(): void {
    this.donViService
      .query()
      .pipe(map((res: HttpResponse<IDonVi[]>) => res.body ?? []))
      .pipe(map((donVis: IDonVi[]) => this.donViService.addDonViToCollectionIfMissing<IDonVi>(donVis, this.donVi?.parent)))
      .subscribe((donVis: IDonVi[]) => this.donVisSharedCollection.set(donVis));
  }
}

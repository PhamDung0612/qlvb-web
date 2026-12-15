import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize } from 'rxjs';

import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IChucVu } from '../chuc-vu.model';
import { ChucVuService } from '../service/chuc-vu.service';

import { ChucVuFormGroup, ChucVuFormService } from './chuc-vu-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-chuc-vu-update',
  templateUrl: './chuc-vu-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class ChucVuUpdate implements OnInit {
  readonly isSaving = signal(false);
  chucVu: IChucVu | null = null;

  protected chucVuService = inject(ChucVuService);
  protected chucVuFormService = inject(ChucVuFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ChucVuFormGroup = this.chucVuFormService.createChucVuFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ chucVu }) => {
      this.chucVu = chucVu;
      if (chucVu) {
        this.updateForm(chucVu);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const chucVu = this.chucVuFormService.getChucVu(this.editForm);
    if (chucVu.id === null) {
      this.subscribeToSaveResponse(this.chucVuService.create(chucVu));
    } else {
      this.subscribeToSaveResponse(this.chucVuService.update(chucVu));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IChucVu | null>): void {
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

  protected updateForm(chucVu: IChucVu): void {
    this.chucVu = chucVu;
    this.chucVuFormService.resetForm(this.editForm, chucVu);
  }
}

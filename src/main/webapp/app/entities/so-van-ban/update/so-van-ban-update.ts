import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { IDonVi } from 'app/entities/don-vi/don-vi.model';
import { DonViService } from 'app/entities/don-vi/service/don-vi.service';
import { HuongVanBan } from 'app/entities/enumerations/huong-van-ban.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { SoVanBanService } from '../service/so-van-ban.service';
import { ISoVanBan } from '../so-van-ban.model';

import { SoVanBanFormGroup, SoVanBanFormService } from './so-van-ban-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-so-van-ban-update',
  templateUrl: './so-van-ban-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class SoVanBanUpdate implements OnInit {
  readonly isSaving = signal(false);
  soVanBan: ISoVanBan | null = null;
  huongVanBanValues = Object.keys(HuongVanBan);

  donVisSharedCollection = signal<IDonVi[]>([]);

  protected soVanBanService = inject(SoVanBanService);
  protected soVanBanFormService = inject(SoVanBanFormService);
  protected donViService = inject(DonViService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: SoVanBanFormGroup = this.soVanBanFormService.createSoVanBanFormGroup();

  compareDonVi = (o1: IDonVi | null, o2: IDonVi | null): boolean => this.donViService.compareDonVi(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ soVanBan }) => {
      this.soVanBan = soVanBan;
      if (soVanBan) {
        this.updateForm(soVanBan);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const soVanBan = this.soVanBanFormService.getSoVanBan(this.editForm);
    if (soVanBan.id === null) {
      this.subscribeToSaveResponse(this.soVanBanService.create(soVanBan));
    } else {
      this.subscribeToSaveResponse(this.soVanBanService.update(soVanBan));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ISoVanBan | null>): void {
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

  protected updateForm(soVanBan: ISoVanBan): void {
    this.soVanBan = soVanBan;
    this.soVanBanFormService.resetForm(this.editForm, soVanBan);

    this.donVisSharedCollection.update(donVis => this.donViService.addDonViToCollectionIfMissing<IDonVi>(donVis, soVanBan.donVi));
  }

  protected loadRelationshipsOptions(): void {
    this.donViService
      .query()
      .pipe(map((res: HttpResponse<IDonVi[]>) => res.body ?? []))
      .pipe(map((donVis: IDonVi[]) => this.donViService.addDonViToCollectionIfMissing<IDonVi>(donVis, this.soVanBan?.donVi)))
      .subscribe((donVis: IDonVi[]) => this.donVisSharedCollection.set(donVis));
  }
}

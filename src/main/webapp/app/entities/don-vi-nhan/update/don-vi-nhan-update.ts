import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { IDonVi } from 'app/entities/don-vi/don-vi.model';
import { DonViService } from 'app/entities/don-vi/service/don-vi.service';
import { KetQuaKiemTra } from 'app/entities/enumerations/ket-qua-kiem-tra.model';
import { TrangThaiNhan } from 'app/entities/enumerations/trang-thai-nhan.model';
import { VanBanService } from 'app/entities/van-ban/service/van-ban.service';
import { IVanBan } from 'app/entities/van-ban/van-ban.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';

import { IDonViNhan } from '../don-vi-nhan.model';
import { DonViNhanService } from '../service/don-vi-nhan.service';

import { DonViNhanFormGroup, DonViNhanFormService } from './don-vi-nhan-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-don-vi-nhan-update',
  templateUrl: './don-vi-nhan-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class DonViNhanUpdate implements OnInit {
  readonly isSaving = signal(false);
  donViNhan: IDonViNhan | null = null;
  trangThaiNhanValues = Object.keys(TrangThaiNhan);
  ketQuaKiemTraValues = Object.keys(KetQuaKiemTra);

  vanBansSharedCollection = signal<IVanBan[]>([]);
  donVisSharedCollection = signal<IDonVi[]>([]);

  protected donViNhanService = inject(DonViNhanService);
  protected donViNhanFormService = inject(DonViNhanFormService);
  protected vanBanService = inject(VanBanService);
  protected donViService = inject(DonViService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: DonViNhanFormGroup = this.donViNhanFormService.createDonViNhanFormGroup();

  compareVanBan = (o1: IVanBan | null, o2: IVanBan | null): boolean => this.vanBanService.compareVanBan(o1, o2);

  compareDonVi = (o1: IDonVi | null, o2: IDonVi | null): boolean => this.donViService.compareDonVi(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ donViNhan }) => {
      this.donViNhan = donViNhan;
      if (donViNhan) {
        this.updateForm(donViNhan);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const donViNhan = this.donViNhanFormService.getDonViNhan(this.editForm);
    if (donViNhan.id === null) {
      this.subscribeToSaveResponse(this.donViNhanService.create(donViNhan));
    } else {
      this.subscribeToSaveResponse(this.donViNhanService.update(donViNhan));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IDonViNhan | null>): void {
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

  protected updateForm(donViNhan: IDonViNhan): void {
    this.donViNhan = donViNhan;
    this.donViNhanFormService.resetForm(this.editForm, donViNhan);

    this.vanBansSharedCollection.update(vanBans =>
      this.vanBanService.addVanBanToCollectionIfMissing<IVanBan>(vanBans, donViNhan.vanBanDi, donViNhan.vanBanDen),
    );
    this.donVisSharedCollection.update(donVis => this.donViService.addDonViToCollectionIfMissing<IDonVi>(donVis, donViNhan.donVi));
  }

  protected loadRelationshipsOptions(): void {
    this.vanBanService
      .query()
      .pipe(map((res: HttpResponse<IVanBan[]>) => res.body ?? []))
      .pipe(
        map((vanBans: IVanBan[]) =>
          this.vanBanService.addVanBanToCollectionIfMissing<IVanBan>(vanBans, this.donViNhan?.vanBanDi, this.donViNhan?.vanBanDen),
        ),
      )
      .subscribe((vanBans: IVanBan[]) => this.vanBansSharedCollection.set(vanBans));

    this.donViService
      .query()
      .pipe(map((res: HttpResponse<IDonVi[]>) => res.body ?? []))
      .pipe(map((donVis: IDonVi[]) => this.donViService.addDonViToCollectionIfMissing<IDonVi>(donVis, this.donViNhan?.donVi)))
      .subscribe((donVis: IDonVi[]) => this.donVisSharedCollection.set(donVis));
  }
}

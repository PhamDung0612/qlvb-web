import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbInputDatepicker } from '@ng-bootstrap/ng-bootstrap/datepicker';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { IDonVi } from 'app/entities/don-vi/don-vi.model';
import { DonViService } from 'app/entities/don-vi/service/don-vi.service';
import { DoKhan } from 'app/entities/enumerations/do-khan.model';
import { DoMat } from 'app/entities/enumerations/do-mat.model';
import { HuongVanBan } from 'app/entities/enumerations/huong-van-ban.model';
import { TrangThaiVanBan } from 'app/entities/enumerations/trang-thai-van-ban.model';
import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { NguoiDungService } from 'app/entities/nguoi-dung/service/nguoi-dung.service';
import { SoVanBanService } from 'app/entities/so-van-ban/service/so-van-ban.service';
import { ISoVanBan } from 'app/entities/so-van-ban/so-van-ban.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { VanBanService } from '../service/van-ban.service';
import { IVanBan } from '../van-ban.model';

import { VanBanFormGroup, VanBanFormService } from './van-ban-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-van-ban-update',
  templateUrl: './van-ban-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbInputDatepicker],
})
export class VanBanUpdate implements OnInit {
  readonly isSaving = signal(false);
  vanBan: IVanBan | null = null;
  huongVanBanValues = Object.keys(HuongVanBan);
  doKhanValues = Object.keys(DoKhan);
  doMatValues = Object.keys(DoMat);
  trangThaiVanBanValues = Object.keys(TrangThaiVanBan);

  donVisSharedCollection = signal<IDonVi[]>([]);
  soVanBansSharedCollection = signal<ISoVanBan[]>([]);
  nguoiDungsSharedCollection = signal<INguoiDung[]>([]);

  protected vanBanService = inject(VanBanService);
  protected vanBanFormService = inject(VanBanFormService);
  protected donViService = inject(DonViService);
  protected soVanBanService = inject(SoVanBanService);
  protected nguoiDungService = inject(NguoiDungService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: VanBanFormGroup = this.vanBanFormService.createVanBanFormGroup();

  compareDonVi = (o1: IDonVi | null, o2: IDonVi | null): boolean => this.donViService.compareDonVi(o1, o2);

  compareSoVanBan = (o1: ISoVanBan | null, o2: ISoVanBan | null): boolean => this.soVanBanService.compareSoVanBan(o1, o2);

  compareNguoiDung = (o1: INguoiDung | null, o2: INguoiDung | null): boolean => this.nguoiDungService.compareNguoiDung(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ vanBan }) => {
      this.vanBan = vanBan;
      if (vanBan) {
        this.updateForm(vanBan);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const vanBan = this.vanBanFormService.getVanBan(this.editForm);
    if (vanBan.id === null) {
      this.subscribeToSaveResponse(this.vanBanService.create(vanBan));
    } else {
      this.subscribeToSaveResponse(this.vanBanService.update(vanBan));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IVanBan | null>): void {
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

  protected updateForm(vanBan: IVanBan): void {
    this.vanBan = vanBan;
    this.vanBanFormService.resetForm(this.editForm, vanBan);

    this.donVisSharedCollection.update(donVis => this.donViService.addDonViToCollectionIfMissing<IDonVi>(donVis, vanBan.donVi));
    this.soVanBansSharedCollection.update(soVanBans =>
      this.soVanBanService.addSoVanBanToCollectionIfMissing<ISoVanBan>(soVanBans, vanBan.soVanBan),
    );
    this.nguoiDungsSharedCollection.update(nguoiDungs =>
      this.nguoiDungService.addNguoiDungToCollectionIfMissing<INguoiDung>(nguoiDungs, vanBan.nguoiTao, vanBan.nguoiXuLy),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.donViService
      .query()
      .pipe(map((res: HttpResponse<IDonVi[]>) => res.body ?? []))
      .pipe(map((donVis: IDonVi[]) => this.donViService.addDonViToCollectionIfMissing<IDonVi>(donVis, this.vanBan?.donVi)))
      .subscribe((donVis: IDonVi[]) => this.donVisSharedCollection.set(donVis));

    this.soVanBanService
      .query()
      .pipe(map((res: HttpResponse<ISoVanBan[]>) => res.body ?? []))
      .pipe(
        map((soVanBans: ISoVanBan[]) => this.soVanBanService.addSoVanBanToCollectionIfMissing<ISoVanBan>(soVanBans, this.vanBan?.soVanBan)),
      )
      .subscribe((soVanBans: ISoVanBan[]) => this.soVanBansSharedCollection.set(soVanBans));

    this.nguoiDungService
      .query()
      .pipe(map((res: HttpResponse<INguoiDung[]>) => res.body ?? []))
      .pipe(
        map((nguoiDungs: INguoiDung[]) =>
          this.nguoiDungService.addNguoiDungToCollectionIfMissing<INguoiDung>(nguoiDungs, this.vanBan?.nguoiTao, this.vanBan?.nguoiXuLy),
        ),
      )
      .subscribe((nguoiDungs: INguoiDung[]) => this.nguoiDungsSharedCollection.set(nguoiDungs));
  }
}

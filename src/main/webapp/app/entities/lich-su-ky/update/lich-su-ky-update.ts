import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { IChungThuSo } from 'app/entities/chung-thu-so/chung-thu-so.model';
import { ChungThuSoService } from 'app/entities/chung-thu-so/service/chung-thu-so.service';
import { LoaiKy } from 'app/entities/enumerations/loai-ky.model';
import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { TepVanBanService } from 'app/entities/tep-van-ban/service/tep-van-ban.service';
import { ITepVanBan } from 'app/entities/tep-van-ban/tep-van-ban.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';

import { ILichSuKy } from '../lich-su-ky.model';
import { LichSuKyService } from '../service/lich-su-ky.service';

import { LichSuKyFormGroup, LichSuKyFormService } from './lich-su-ky-form.service';
import { NguoiDungService } from 'app/entities/nguoi-dung/service/nguoi-dung.service';
import { KetQuaKy } from 'app/entities/enumerations/ket-qua-ky.model';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-lich-su-ky-update',
  templateUrl: './lich-su-ky-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class LichSuKyUpdate implements OnInit {
  readonly isSaving = signal(false);
  lichSuKy: ILichSuKy | null = null;
  loaiKyValues = Object.keys(LoaiKy);
  ketQuaKyValues = Object.keys(KetQuaKy);

  tepVanBansSharedCollection = signal<ITepVanBan[]>([]);
  nguoiDungsSharedCollection = signal<INguoiDung[]>([]);
  chungThuSosSharedCollection = signal<IChungThuSo[]>([]);

  protected lichSuKyService = inject(LichSuKyService);
  protected lichSuKyFormService = inject(LichSuKyFormService);
  protected tepVanBanService = inject(TepVanBanService);
  protected nguoiDungService = inject(NguoiDungService);
  protected chungThuSoService = inject(ChungThuSoService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: LichSuKyFormGroup = this.lichSuKyFormService.createLichSuKyFormGroup();

  compareTepVanBan = (o1: ITepVanBan | null, o2: ITepVanBan | null): boolean => this.tepVanBanService.compareTepVanBan(o1, o2);

  compareNguoiDung = (o1: INguoiDung | null, o2: INguoiDung | null): boolean => this.nguoiDungService.compareNguoiDung(o1, o2);

  compareChungThuSo = (o1: IChungThuSo | null, o2: IChungThuSo | null): boolean => this.chungThuSoService.compareChungThuSo(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ lichSuKy }) => {
      this.lichSuKy = lichSuKy;
      if (lichSuKy) {
        this.updateForm(lichSuKy);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const lichSuKy = this.lichSuKyFormService.getLichSuKy(this.editForm);
    if (lichSuKy.id === null) {
      this.subscribeToSaveResponse(this.lichSuKyService.create(lichSuKy));
    } else {
      this.subscribeToSaveResponse(this.lichSuKyService.update(lichSuKy));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ILichSuKy | null>): void {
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

  protected updateForm(lichSuKy: ILichSuKy): void {
    this.lichSuKy = lichSuKy;
    this.lichSuKyFormService.resetForm(this.editForm, lichSuKy);

    this.tepVanBansSharedCollection.update(tepVanBans =>
      this.tepVanBanService.addTepVanBanToCollectionIfMissing<ITepVanBan>(tepVanBans, lichSuKy.tepVanBan),
    );
    this.nguoiDungsSharedCollection.update(nguoiDungs =>
      this.nguoiDungService.addNguoiDungToCollectionIfMissing<INguoiDung>(nguoiDungs, lichSuKy.nguoiDung),
    );
    this.chungThuSosSharedCollection.update(chungThuSos =>
      this.chungThuSoService.addChungThuSoToCollectionIfMissing<IChungThuSo>(chungThuSos, lichSuKy.chungThuSo),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.tepVanBanService
      .query()
      .pipe(map((res: HttpResponse<ITepVanBan[]>) => res.body ?? []))
      .pipe(
        map((tepVanBans: ITepVanBan[]) =>
          this.tepVanBanService.addTepVanBanToCollectionIfMissing<ITepVanBan>(tepVanBans, this.lichSuKy?.tepVanBan),
        ),
      )
      .subscribe((tepVanBans: ITepVanBan[]) => this.tepVanBansSharedCollection.set(tepVanBans));

    this.nguoiDungService
      .query()
      .pipe(map((res: HttpResponse<INguoiDung[]>) => res.body ?? []))
      .pipe(
        map((nguoiDungs: INguoiDung[]) =>
          this.nguoiDungService.addNguoiDungToCollectionIfMissing<INguoiDung>(nguoiDungs, this.lichSuKy?.nguoiDung),
        ),
      )
      .subscribe((nguoiDungs: INguoiDung[]) => this.nguoiDungsSharedCollection.set(nguoiDungs));

    this.chungThuSoService
      .query()
      .pipe(map((res: HttpResponse<IChungThuSo[]>) => res.body ?? []))
      .pipe(
        map((chungThuSos: IChungThuSo[]) =>
          this.chungThuSoService.addChungThuSoToCollectionIfMissing<IChungThuSo>(chungThuSos, this.lichSuKy?.chungThuSo),
        ),
      )
      .subscribe((chungThuSos: IChungThuSo[]) => this.chungThuSosSharedCollection.set(chungThuSos));
  }
}

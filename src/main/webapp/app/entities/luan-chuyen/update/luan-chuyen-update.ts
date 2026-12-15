import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { HanhDongLuanChuyen } from 'app/entities/enumerations/hanh-dong-luan-chuyen.model';
import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { NguoiDungService } from 'app/entities/nguoi-dung/service/nguoi-dung.service';
import { VanBanService } from 'app/entities/van-ban/service/van-ban.service';
import { IVanBan } from 'app/entities/van-ban/van-ban.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { ILuanChuyen } from '../luan-chuyen.model';
import { LuanChuyenService } from '../service/luan-chuyen.service';

import { LuanChuyenFormGroup, LuanChuyenFormService } from './luan-chuyen-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-luan-chuyen-update',
  templateUrl: './luan-chuyen-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class LuanChuyenUpdate implements OnInit {
  readonly isSaving = signal(false);
  luanChuyen: ILuanChuyen | null = null;
  hanhDongLuanChuyenValues = Object.keys(HanhDongLuanChuyen);

  vanBansSharedCollection = signal<IVanBan[]>([]);
  nguoiDungsSharedCollection = signal<INguoiDung[]>([]);

  protected luanChuyenService = inject(LuanChuyenService);
  protected luanChuyenFormService = inject(LuanChuyenFormService);
  protected vanBanService = inject(VanBanService);
  protected nguoiDungService = inject(NguoiDungService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: LuanChuyenFormGroup = this.luanChuyenFormService.createLuanChuyenFormGroup();

  compareVanBan = (o1: IVanBan | null, o2: IVanBan | null): boolean => this.vanBanService.compareVanBan(o1, o2);

  compareNguoiDung = (o1: INguoiDung | null, o2: INguoiDung | null): boolean => this.nguoiDungService.compareNguoiDung(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ luanChuyen }) => {
      this.luanChuyen = luanChuyen;
      if (luanChuyen) {
        this.updateForm(luanChuyen);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const luanChuyen = this.luanChuyenFormService.getLuanChuyen(this.editForm);
    if (luanChuyen.id === null) {
      this.subscribeToSaveResponse(this.luanChuyenService.create(luanChuyen));
    } else {
      this.subscribeToSaveResponse(this.luanChuyenService.update(luanChuyen));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ILuanChuyen | null>): void {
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

  protected updateForm(luanChuyen: ILuanChuyen): void {
    this.luanChuyen = luanChuyen;
    this.luanChuyenFormService.resetForm(this.editForm, luanChuyen);

    this.vanBansSharedCollection.update(vanBans => this.vanBanService.addVanBanToCollectionIfMissing<IVanBan>(vanBans, luanChuyen.vanBan));
    this.nguoiDungsSharedCollection.update(nguoiDungs =>
      this.nguoiDungService.addNguoiDungToCollectionIfMissing<INguoiDung>(nguoiDungs, luanChuyen.nguoiGui, luanChuyen.nguoiNhan),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.vanBanService
      .query()
      .pipe(map((res: HttpResponse<IVanBan[]>) => res.body ?? []))
      .pipe(map((vanBans: IVanBan[]) => this.vanBanService.addVanBanToCollectionIfMissing<IVanBan>(vanBans, this.luanChuyen?.vanBan)))
      .subscribe((vanBans: IVanBan[]) => this.vanBansSharedCollection.set(vanBans));

    this.nguoiDungService
      .query()
      .pipe(map((res: HttpResponse<INguoiDung[]>) => res.body ?? []))
      .pipe(
        map((nguoiDungs: INguoiDung[]) =>
          this.nguoiDungService.addNguoiDungToCollectionIfMissing<INguoiDung>(
            nguoiDungs,
            this.luanChuyen?.nguoiGui,
            this.luanChuyen?.nguoiNhan,
          ),
        ),
      )
      .subscribe((nguoiDungs: INguoiDung[]) => this.nguoiDungsSharedCollection.set(nguoiDungs));
  }
}

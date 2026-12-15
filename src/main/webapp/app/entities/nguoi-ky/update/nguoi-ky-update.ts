import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { LoaiKy } from 'app/entities/enumerations/loai-ky.model';
import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { NguoiDungService } from 'app/entities/nguoi-dung/service/nguoi-dung.service';
import { TepVanBanService } from 'app/entities/tep-van-ban/service/tep-van-ban.service';
import { ITepVanBan } from 'app/entities/tep-van-ban/tep-van-ban.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { INguoiKy } from '../nguoi-ky.model';
import { NguoiKyService } from '../service/nguoi-ky.service';

import { NguoiKyFormGroup, NguoiKyFormService } from './nguoi-ky-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-nguoi-ky-update',
  templateUrl: './nguoi-ky-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class NguoiKyUpdate implements OnInit {
  readonly isSaving = signal(false);
  nguoiKy: INguoiKy | null = null;
  loaiKyValues = Object.keys(LoaiKy);

  tepVanBansSharedCollection = signal<ITepVanBan[]>([]);
  nguoiDungsSharedCollection = signal<INguoiDung[]>([]);

  protected nguoiKyService = inject(NguoiKyService);
  protected nguoiKyFormService = inject(NguoiKyFormService);
  protected tepVanBanService = inject(TepVanBanService);
  protected nguoiDungService = inject(NguoiDungService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: NguoiKyFormGroup = this.nguoiKyFormService.createNguoiKyFormGroup();

  compareTepVanBan = (o1: ITepVanBan | null, o2: ITepVanBan | null): boolean => this.tepVanBanService.compareTepVanBan(o1, o2);

  compareNguoiDung = (o1: INguoiDung | null, o2: INguoiDung | null): boolean => this.nguoiDungService.compareNguoiDung(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ nguoiKy }) => {
      this.nguoiKy = nguoiKy;
      if (nguoiKy) {
        this.updateForm(nguoiKy);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const nguoiKy = this.nguoiKyFormService.getNguoiKy(this.editForm);
    if (nguoiKy.id === null) {
      this.subscribeToSaveResponse(this.nguoiKyService.create(nguoiKy));
    } else {
      this.subscribeToSaveResponse(this.nguoiKyService.update(nguoiKy));
    }
  }

  protected subscribeToSaveResponse(result: Observable<INguoiKy | null>): void {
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

  protected updateForm(nguoiKy: INguoiKy): void {
    this.nguoiKy = nguoiKy;
    this.nguoiKyFormService.resetForm(this.editForm, nguoiKy);

    this.tepVanBansSharedCollection.update(tepVanBans =>
      this.tepVanBanService.addTepVanBanToCollectionIfMissing<ITepVanBan>(tepVanBans, nguoiKy.tepVanBan),
    );
    this.nguoiDungsSharedCollection.update(nguoiDungs =>
      this.nguoiDungService.addNguoiDungToCollectionIfMissing<INguoiDung>(nguoiDungs, nguoiKy.nguoiDung),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.tepVanBanService
      .query()
      .pipe(map((res: HttpResponse<ITepVanBan[]>) => res.body ?? []))
      .pipe(
        map((tepVanBans: ITepVanBan[]) =>
          this.tepVanBanService.addTepVanBanToCollectionIfMissing<ITepVanBan>(tepVanBans, this.nguoiKy?.tepVanBan),
        ),
      )
      .subscribe((tepVanBans: ITepVanBan[]) => this.tepVanBansSharedCollection.set(tepVanBans));

    this.nguoiDungService
      .query()
      .pipe(map((res: HttpResponse<INguoiDung[]>) => res.body ?? []))
      .pipe(
        map((nguoiDungs: INguoiDung[]) =>
          this.nguoiDungService.addNguoiDungToCollectionIfMissing<INguoiDung>(nguoiDungs, this.nguoiKy?.nguoiDung),
        ),
      )
      .subscribe((nguoiDungs: INguoiDung[]) => this.nguoiDungsSharedCollection.set(nguoiDungs));
  }
}

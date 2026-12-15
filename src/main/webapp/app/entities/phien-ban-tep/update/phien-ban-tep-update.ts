import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { NguoiDungService } from 'app/entities/nguoi-dung/service/nguoi-dung.service';
import { TepVanBanService } from 'app/entities/tep-van-ban/service/tep-van-ban.service';
import { ITepVanBan } from 'app/entities/tep-van-ban/tep-van-ban.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IPhienBanTep } from '../phien-ban-tep.model';
import { PhienBanTepService } from '../service/phien-ban-tep.service';

import { PhienBanTepFormGroup, PhienBanTepFormService } from './phien-ban-tep-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-phien-ban-tep-update',
  templateUrl: './phien-ban-tep-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class PhienBanTepUpdate implements OnInit {
  readonly isSaving = signal(false);
  phienBanTep: IPhienBanTep | null = null;

  tepVanBansSharedCollection = signal<ITepVanBan[]>([]);
  nguoiDungsSharedCollection = signal<INguoiDung[]>([]);

  protected phienBanTepService = inject(PhienBanTepService);
  protected phienBanTepFormService = inject(PhienBanTepFormService);
  protected tepVanBanService = inject(TepVanBanService);
  protected nguoiDungService = inject(NguoiDungService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: PhienBanTepFormGroup = this.phienBanTepFormService.createPhienBanTepFormGroup();

  compareTepVanBan = (o1: ITepVanBan | null, o2: ITepVanBan | null): boolean => this.tepVanBanService.compareTepVanBan(o1, o2);

  compareNguoiDung = (o1: INguoiDung | null, o2: INguoiDung | null): boolean => this.nguoiDungService.compareNguoiDung(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ phienBanTep }) => {
      this.phienBanTep = phienBanTep;
      if (phienBanTep) {
        this.updateForm(phienBanTep);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const phienBanTep = this.phienBanTepFormService.getPhienBanTep(this.editForm);
    if (phienBanTep.id === null) {
      this.subscribeToSaveResponse(this.phienBanTepService.create(phienBanTep));
    } else {
      this.subscribeToSaveResponse(this.phienBanTepService.update(phienBanTep));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IPhienBanTep | null>): void {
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

  protected updateForm(phienBanTep: IPhienBanTep): void {
    this.phienBanTep = phienBanTep;
    this.phienBanTepFormService.resetForm(this.editForm, phienBanTep);

    this.tepVanBansSharedCollection.update(tepVanBans =>
      this.tepVanBanService.addTepVanBanToCollectionIfMissing<ITepVanBan>(tepVanBans, phienBanTep.tepVanBan),
    );
    this.nguoiDungsSharedCollection.update(nguoiDungs =>
      this.nguoiDungService.addNguoiDungToCollectionIfMissing<INguoiDung>(nguoiDungs, phienBanTep.nguoiTao),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.tepVanBanService
      .query()
      .pipe(map((res: HttpResponse<ITepVanBan[]>) => res.body ?? []))
      .pipe(
        map((tepVanBans: ITepVanBan[]) =>
          this.tepVanBanService.addTepVanBanToCollectionIfMissing<ITepVanBan>(tepVanBans, this.phienBanTep?.tepVanBan),
        ),
      )
      .subscribe((tepVanBans: ITepVanBan[]) => this.tepVanBansSharedCollection.set(tepVanBans));

    this.nguoiDungService
      .query()
      .pipe(map((res: HttpResponse<INguoiDung[]>) => res.body ?? []))
      .pipe(
        map((nguoiDungs: INguoiDung[]) =>
          this.nguoiDungService.addNguoiDungToCollectionIfMissing<INguoiDung>(nguoiDungs, this.phienBanTep?.nguoiTao),
        ),
      )
      .subscribe((nguoiDungs: INguoiDung[]) => this.nguoiDungsSharedCollection.set(nguoiDungs));
  }
}

import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { TrangThaiKyTep } from 'app/entities/enumerations/trang-thai-ky-tep.model';
import { VanBanService } from 'app/entities/van-ban/service/van-ban.service';
import { IVanBan } from 'app/entities/van-ban/van-ban.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { TepVanBanService } from '../service/tep-van-ban.service';
import { ITepVanBan } from '../tep-van-ban.model';

import { TepVanBanFormGroup, TepVanBanFormService } from './tep-van-ban-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-tep-van-ban-update',
  templateUrl: './tep-van-ban-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class TepVanBanUpdate implements OnInit {
  readonly isSaving = signal(false);
  tepVanBan: ITepVanBan | null = null;
  trangThaiKyTepValues = Object.keys(TrangThaiKyTep);

  vanBansSharedCollection = signal<IVanBan[]>([]);

  protected tepVanBanService = inject(TepVanBanService);
  protected tepVanBanFormService = inject(TepVanBanFormService);
  protected vanBanService = inject(VanBanService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: TepVanBanFormGroup = this.tepVanBanFormService.createTepVanBanFormGroup();

  compareVanBan = (o1: IVanBan | null, o2: IVanBan | null): boolean => this.vanBanService.compareVanBan(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ tepVanBan }) => {
      this.tepVanBan = tepVanBan;
      if (tepVanBan) {
        this.updateForm(tepVanBan);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const tepVanBan = this.tepVanBanFormService.getTepVanBan(this.editForm);
    if (tepVanBan.id === null) {
      this.subscribeToSaveResponse(this.tepVanBanService.create(tepVanBan));
    } else {
      this.subscribeToSaveResponse(this.tepVanBanService.update(tepVanBan));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ITepVanBan | null>): void {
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

  protected updateForm(tepVanBan: ITepVanBan): void {
    this.tepVanBan = tepVanBan;
    this.tepVanBanFormService.resetForm(this.editForm, tepVanBan);

    this.vanBansSharedCollection.update(vanBans => this.vanBanService.addVanBanToCollectionIfMissing<IVanBan>(vanBans, tepVanBan.vanBan));
  }

  protected loadRelationshipsOptions(): void {
    this.vanBanService
      .query()
      .pipe(map((res: HttpResponse<IVanBan[]>) => res.body ?? []))
      .pipe(map((vanBans: IVanBan[]) => this.vanBanService.addVanBanToCollectionIfMissing<IVanBan>(vanBans, this.tepVanBan?.vanBan)))
      .subscribe((vanBans: IVanBan[]) => this.vanBansSharedCollection.set(vanBans));
  }
}

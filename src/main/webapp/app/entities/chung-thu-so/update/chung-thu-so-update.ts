import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { TrangThaiChungThu } from 'app/entities/enumerations/trang-thai-chung-thu.model';
import { INguoiDung } from 'app/entities/nguoi-dung/nguoi-dung.model';
import { NguoiDungService } from 'app/entities/nguoi-dung/service/nguoi-dung.service';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IChungThuSo } from '../chung-thu-so.model';
import { ChungThuSoService } from '../service/chung-thu-so.service';

import { ChungThuSoFormGroup, ChungThuSoFormService } from './chung-thu-so-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-chung-thu-so-update',
  templateUrl: './chung-thu-so-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class ChungThuSoUpdate implements OnInit {
  readonly isSaving = signal(false);
  chungThuSo: IChungThuSo | null = null;
  trangThaiChungThuValues = Object.keys(TrangThaiChungThu);

  nguoiDungsSharedCollection = signal<INguoiDung[]>([]);

  protected chungThuSoService = inject(ChungThuSoService);
  protected chungThuSoFormService = inject(ChungThuSoFormService);
  protected nguoiDungService = inject(NguoiDungService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ChungThuSoFormGroup = this.chungThuSoFormService.createChungThuSoFormGroup();

  compareNguoiDung = (o1: INguoiDung | null, o2: INguoiDung | null): boolean => this.nguoiDungService.compareNguoiDung(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ chungThuSo }) => {
      this.chungThuSo = chungThuSo;
      if (chungThuSo) {
        this.updateForm(chungThuSo);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const chungThuSo = this.chungThuSoFormService.getChungThuSo(this.editForm);
    if (chungThuSo.id === null) {
      this.subscribeToSaveResponse(this.chungThuSoService.create(chungThuSo));
    } else {
      this.subscribeToSaveResponse(this.chungThuSoService.update(chungThuSo));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IChungThuSo | null>): void {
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

  protected updateForm(chungThuSo: IChungThuSo): void {
    this.chungThuSo = chungThuSo;
    this.chungThuSoFormService.resetForm(this.editForm, chungThuSo);

    this.nguoiDungsSharedCollection.update(nguoiDungs =>
      this.nguoiDungService.addNguoiDungToCollectionIfMissing<INguoiDung>(nguoiDungs, chungThuSo.nguoiDung),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.nguoiDungService
      .query()
      .pipe(map((res: HttpResponse<INguoiDung[]>) => res.body ?? []))
      .pipe(
        map((nguoiDungs: INguoiDung[]) =>
          this.nguoiDungService.addNguoiDungToCollectionIfMissing<INguoiDung>(nguoiDungs, this.chungThuSo?.nguoiDung),
        ),
      )
      .subscribe((nguoiDungs: INguoiDung[]) => this.nguoiDungsSharedCollection.set(nguoiDungs));
  }
}

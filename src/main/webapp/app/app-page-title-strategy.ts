import { Injectable, inject } from '@angular/core';
import { RouterStateSnapshot, TitleStrategy } from '@angular/router';

import { TranslateService } from '@ngx-translate/core';

@Injectable()
export class AppPageTitleStrategy extends TitleStrategy {
  private readonly translateService = inject(TranslateService);

  override updateTitle(routerState: RouterStateSnapshot): void {
    let pageTitle = this.buildTitle(routerState);
    pageTitle ??= 'global.title';
    const khoa = pageTitle;
    this.translateService.get(khoa).subscribe((title: string) => {
      // tiêu đề tiếng Việt viết thẳng trong route (màn ký số) không có khóa dịch
      document.title = title.startsWith('translation-not-found') ? khoa : title;
    });
  }
}

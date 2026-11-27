import { ChangeDetectionStrategy, Component, DOCUMENT, ElementRef, inject, RendererFactory2 } from '@angular/core';

@Component({
  selector: 'netz-print',
  standalone: true,
  template: `
    <div class="printable-content-wrapper">
      <div class="printable-content">
        <ng-content />
      </div>
    </div>
  `,
  styles: `
    .printable-content-wrapper {
      display: none;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PrintComponent {
  private rendererFactory: RendererFactory2 = inject(RendererFactory2);
  private el: ElementRef = inject(ElementRef);
  private readonly document = inject(DOCUMENT);

  private renderer = this.rendererFactory.createRenderer(null, null);
  private styleElement: HTMLStyleElement;

  print(fileName: string) {
    this.enablePrintStyles();
    this.setTitle(fileName);
    this.printContent();
    this.disablePrintStyles();
  }

  enablePrintStyles(): void {
    this.styleElement = this.renderer.createElement('style');

    this.styleElement.textContent = `
        @media print {
          body * {
            visibility: hidden;
          }

          .printable-content-wrapper * {
            visibility: visible;
            max-width: 100%;
          }

          .printable-content {
            position: absolute;
            left: 0;
            top: 0;
          }
          
          a[govuklink], a[govuklink]:hover, a[govuklink]:visited, a[govuklink]:active {
            pointer-events: none;
            cursor: default;
            text-decoration: none;
            color: unset!important;
          }
          strong.govuk-tag {
            color: unset!important;
            background-color: none!important;
          }
      }
    `;

    this.renderer.appendChild(this.document.head, this.styleElement);
  }

  disablePrintStyles(): void {
    if (this.styleElement) {
      this.renderer.removeChild(this.document.head, this.styleElement);
    }
  }

  setTitle(fileName: string): void {
    this.document.title = fileName;
  }

  printContent(): void {
    const printableContent = this.el.nativeElement.querySelector('.printable-content-wrapper');

    for (const anchor of printableContent.querySelectorAll('a[href]')) {
      anchor.removeAttribute('href');
    }

    const clonedElement = printableContent.cloneNode(true);
    this.renderer.appendChild(this.document.body, clonedElement);
    this.renderer.setStyle(clonedElement, 'display', 'block');

    window.print();

    if (clonedElement) {
      this.renderer.removeChild(this.document.body, clonedElement);
    }
  }
}

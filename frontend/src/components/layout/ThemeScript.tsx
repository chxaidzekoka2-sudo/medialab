// პირველ დახატვამდე: შენახული არჩევანი, თუ არა – მოწყობილობის პარამეტრი. ასე გვერდი თეთრად არ „აციმციმდება“.
const script = `(function(){try{var t=localStorage.getItem("theme");if(t!=="dark"&&t!=="light")t=matchMedia("(prefers-color-scheme: dark)").matches?"dark":"light";document.documentElement.dataset.theme=t}catch(e){}})()`;

export function ThemeScript() {
  return <script dangerouslySetInnerHTML={{ __html: script }} />;
}

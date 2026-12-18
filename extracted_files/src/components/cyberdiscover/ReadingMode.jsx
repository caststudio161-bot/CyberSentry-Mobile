import React, { useEffect, useState } from "react";
import { base44 } from "@/api/base44Client";
import { BookOpen, Loader2, AlertTriangle, Type } from "lucide-react";
import ReactMarkdown from "react-markdown";

// Tryb czytania — pobiera czytelną treść otwartej strony (tytuł + tekst + zdjęcia)
// bez reklam, pasków bocznych i szumu, i renderuje ją w aplikacji zamiast iframe.
export default function ReadingMode({ url }) {
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [data, setData] = useState(null);
  const [fontScale, setFontScale] = useState(1);

  useEffect(() => {
    let alive = true;
    setLoading(true); setError(""); setData(null);
    (async () => {
      try {
        const res = await base44.integrations.Core.InvokeLLM({
          prompt:
            `Visit the web page at this URL and extract a clean, distraction-free reading version.\n\nURL: ${url}\n\nReturn:\n` +
            `- title: the article title (or the page title if not an article)\n` +
            `- byline: author and/or publish date if available, otherwise empty string\n` +
            `- is_article: true only if this page is a single readable article; false for homepages, listings, app dashboards, search results, video pages, etc.\n` +
            `- content: the main body as clean Markdown.\n` +
            `  * When is_article is true: the full article text with paragraphs preserved. Embed the main images inline as Markdown images using their public URLs, placed roughly where they appear. EXCLUDE all advertisements, navigation, sidebars, related-articles, cookie banners, popups, social-share widgets, newsletter signups, footer links, comments and promotional/boilerplate content. Keep only the article text and its images.\n` +
            `  * When is_article is false: a short factual summary (3-6 sentences) of what the page is about, with no images.\n` +
            `Do not invent content. If the page cannot be read, set content to a short note explaining that.`,
          add_context_from_internet: true,
          model: "gemini_3_flash",
          response_json_schema: {
            type: "object",
            properties: {
              title: { type: "string" },
              byline: { type: "string" },
              is_article: { type: "boolean" },
              content: { type: "string" }
            },
            required: ["title", "content"]
          }
        });
        if (!alive) return;
        setData(res);
      } catch (e) {
        if (!alive) return;
        setError(e?.message || "Nie udało się załadować trybu czytania.");
      } finally {
        if (alive) setLoading(false);
      }
    })();
    return () => { alive = false; };
  }, [url]);

  return (
    <div className="rounded-2xl border border-white/10 bg-[#0b1120] text-slate-100 overflow-hidden flex flex-col" style={{ height: "70vh" }}>
      <div className="flex items-center justify-between px-4 py-2.5 border-b border-white/10 bg-[#0a0f1c] shrink-0">
        <span className="flex items-center gap-1.5 text-xs text-cyan-300 font-semibold"><BookOpen className="w-4 h-4" /> Tryb czytania</span>
        <div className="flex items-center gap-1">
          <button onClick={() => setFontScale((s) => Math.max(0.85, +(s - 0.15).toFixed(2)))} className="min-w-[36px] min-h-[36px] flex items-center justify-center rounded-lg text-slate-300 hover:bg-white/10 text-sm font-bold">A−</button>
          <button onClick={() => setFontScale(1)} className="min-w-[36px] min-h-[36px] flex items-center justify-center rounded-lg text-slate-300 hover:bg-white/10" title="Reset"><Type className="w-4 h-4" /></button>
          <button onClick={() => setFontScale((s) => Math.min(1.6, +(s + 0.15).toFixed(2)))} className="min-w-[36px] min-h-[36px] flex items-center justify-center rounded-lg text-slate-300 hover:bg-white/10 text-sm font-bold">A+</button>
        </div>
      </div>
      <div className="overflow-y-auto px-5 py-6 flex-1">
        {loading ? (
          <div className="flex flex-col items-center justify-center py-20 gap-3">
            <Loader2 className="w-7 h-7 text-cyan-400 animate-spin" />
            <p className="text-sm text-slate-400">Wczytywanie czytelnej wersji strony…</p>
          </div>
        ) : error ? (
          <div className="flex flex-col items-center justify-center py-16 gap-3 text-center">
            <AlertTriangle className="w-8 h-8 text-amber-400" />
            <p className="text-sm text-slate-300">{error}</p>
            <a href={url} target="_blank" rel="noopener noreferrer" className="text-cyan-400 text-xs underline">Otwórz oryginał</a>
          </div>
        ) : (
          <article className="max-w-2xl mx-auto" style={{ fontSize: `${fontScale}rem`, lineHeight: 1.75 }}>
            <h1 className="font-bold text-white mb-1" style={{ fontSize: `${1.5 * fontScale}rem` }}>{data?.title}</h1>
            {data?.byline ? <p className="text-xs text-slate-400 mb-4">{data.byline}</p> : null}
            {data && data.is_article === false ? (
              <p className="text-[11px] text-amber-300/80 mb-4 italic">To nie jest artykuł — pokazujemy podsumowanie strony.</p>
            ) : null}
            <ReactMarkdown
              components={{
                h1: ({ node, ...p }) => <h1 className="font-bold text-white mt-6 mb-2" style={{ fontSize: `${1.3 * fontScale}rem` }} {...p} />,
                h2: ({ node, ...p }) => <h2 className="font-bold text-white mt-5 mb-2" style={{ fontSize: `${1.15 * fontScale}rem` }} {...p} />,
                h3: ({ node, ...p }) => <h3 className="font-semibold text-slate-100 mt-4 mb-1" style={{ fontSize: `${1.05 * fontScale}rem` }} {...p} />,
                p: ({ node, ...p }) => <p className="text-slate-200 mb-4" {...p} />,
                img: ({ node, ...p }) => <img className="rounded-xl my-4 max-w-full h-auto" loading="lazy" {...p} />,
                a: ({ node, ...p }) => <a className="text-cyan-400 underline break-words" target="_blank" rel="noopener noreferrer" {...p} />,
                ul: ({ node, ...p }) => <ul className="list-disc list-inside text-slate-200 mb-4 space-y-1" {...p} />,
                ol: ({ node, ...p }) => <ol className="list-decimal list-inside text-slate-200 mb-4 space-y-1" {...p} />,
                blockquote: ({ node, ...p }) => <blockquote className="border-l-2 border-cyan-500/50 pl-4 italic text-slate-300 my-4" {...p} />,
                code: ({ node, ...p }) => <code className="font-mono text-emerald-300 bg-white/5 px-1.5 py-0.5 rounded text-sm" {...p} />,
                pre: ({ node, ...p }) => <pre className="font-mono text-emerald-200 bg-black/40 p-3 rounded-xl overflow-x-auto my-4 text-xs" {...p} />
              }}
            >
              {data?.content || ""}
            </ReactMarkdown>
            <p className="text-[10px] text-slate-600 mt-8 pt-4 border-t border-white/10 break-all">Treść wygenerowana w trybie czytania CyberDiscover · <a href={url} target="_blank" rel="noopener noreferrer" className="underline">{url}</a></p>
          </article>
        )}
      </div>
    </div>
  );
}
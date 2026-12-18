import React, { useEffect } from "react";
import ReactMarkdown from "react-markdown";
import { X, Lightbulb, Calendar, Tag } from "lucide-react";

export default function ArticleReader({ article, onClose }) {
  useEffect(() => {
    const onKey = (e) => e.key === "Escape" && onClose();
    window.addEventListener("keydown", onKey);
    document.body.style.overflow = "hidden";
    return () => {
      window.removeEventListener("keydown", onKey);
      document.body.style.overflow = "";
    };
  }, [onClose]);

  if (!article) return null;

  return (
    <div className="fixed inset-0 z-[70] bg-black/80 backdrop-blur-sm overflow-y-auto" onClick={onClose}>
      <div className="min-h-full flex items-start justify-center p-4 py-8">
        <div
          className="w-full max-w-2xl rounded-2xl bg-[#0a0f1c] border border-slate-800 overflow-hidden"
          onClick={(e) => e.stopPropagation()}
        >
          {article.image_url && (
            <div className="aspect-video bg-slate-950">
              <img src={article.image_url} alt={article.title} className="w-full h-full object-cover" />
            </div>
          )}
          <div className="p-6">
            <div className="flex items-center justify-between mb-4">
              <div className="flex items-center gap-2 text-xs text-slate-500">
                <Calendar className="w-3.5 h-3.5" />
                {new Date(article.created_date).toLocaleDateString()}
                {article.tags && (
                  <span className="flex items-center gap-1 ml-2">
                    <Tag className="w-3.5 h-3.5" />
                    {article.tags}
                  </span>
                )}
              </div>
              <button onClick={onClose} aria-label="Zamknij" className="min-w-[40px] min-h-[40px] rounded-lg text-slate-400 hover:text-slate-200 hover:bg-slate-800 flex items-center justify-center">
                <X className="w-5 h-5" />
              </button>
            </div>
            <h1 className="text-2xl font-bold leading-tight mb-2">{article.title}</h1>
            {article.excerpt && <p className="text-slate-400 text-sm mb-5">{article.excerpt}</p>}
            <div className="prose prose-invert prose-sm max-w-none prose-headings:text-slate-100 prose-p:text-slate-300 prose-a:text-cyan-400 prose-li:text-slate-300 prose-strong:text-slate-100">
              <ReactMarkdown>{article.body}</ReactMarkdown>
            </div>
            {article.lifehack && (
              <div className="mt-6 rounded-xl bg-teal-500/10 border border-teal-500/30 p-4">
                <div className="flex items-center gap-2 text-teal-400 font-semibold text-sm mb-1.5">
                  <Lightbulb className="w-4 h-4" /> 💡 Lifehack
                </div>
                <p className="text-sm text-slate-200">{article.lifehack}</p>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
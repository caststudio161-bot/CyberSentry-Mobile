import React, { useState } from "react";
import {
  Shield,
  Zap,
  BarChart3,
  Globe,
  Check,
  Star,
  ArrowRight,
  ChevronDown,
  DollarSign,
} from "lucide-react";

const WEBSHOP_URL = "https://webshop.net-syncpower.com";
const MARKET_LOGO_SRC = "/assets/aistudio/1797822306590_2272e2b5.png";

const STATS = [
  { value: "10K+", label: "Happy Customers" },
  { value: "99.9%", label: "Uptime" },
  { value: "24/7", label: "Support" },
  { value: "50+", label: "Countries" },
];

const FEATURES = [
  {
    icon: Shield,
    title: "Secure Solutions",
    description: "Protect data with top security features.",
    bullets: ["Easy to set up and use", "Works on all devices"],
  },
  {
    icon: Zap,
    title: "Fast Setup",
    description: "Deploy tools swiftly and efficiently.",
    bullets: ["Easy to set up and use", "Works on all devices"],
  },
  {
    icon: BarChart3,
    title: "Boost Performance",
    description: "Enhance your business's productivity.",
    bullets: ["Easy to set up and use", "Works on all devices"],
  },
  {
    icon: Globe,
    title: "Global Access",
    description: "Reach customers worldwide effortlessly.",
    bullets: ["Easy to set up and use", "Works on all devices"],
  },
];

const PLANS = [
  {
    title: "AI Content Engine",
    subtitle: "Generate effective content quickly.",
    popular: false,
    items: [
      "Content Automation",
      "SEO Optimization",
      "Plagiarism Detection",
      "Multi-language Support",
    ],
  },
  {
    title: "Social Media Growth",
    subtitle: "Expand your brand effortlessly.",
    popular: true,
    items: [
      "Targeted Campaigns",
      "Engagement Analytics",
      "Growth Strategies",
      "Influencer Connections",
      "Automated Posting",
    ],
  },
  {
    title: "Cloud Storage",
    subtitle: "Reliable, secure data storage.",
    popular: false,
    items: [
      "Large Capacity",
      "Data Encryption",
      "Easy Sharing",
      "Remote Access",
      "File Synchronization",
      "Advanced Security",
    ],
  },
];

const TESTIMONIALS = [
  {
    initial: "J",
    quote: '"Using AI Content Engine, our content production doubled with improved quality."',
    author: "John D.",
    role: "Content Manager",
  },
  {
    initial: "S",
    quote: '"Social Media Growth tools helped us significantly increase our online presence."',
    author: "Sarah P.",
    role: "Marketing Director",
  },
  {
    initial: "M",
    quote: '"Cloud Storage keeps our data secure and accessible anywhere."',
    author: "Mike W.",
    role: "IT Specialist",
  },
];

const FAQS = [
  {
    id: "faq-item-0",
    question: "How secure is the cloud storage?",
    answer:
      "Our cloud storage uses advanced encryption and security protocols to protect your data.",
  },
  {
    id: "faq-item-1",
    question: "Can AI Content Engine integrate with my CMS?",
    answer:
      "Yes, it seamlessly integrates with popular CMS platforms for smooth operation.",
  },
  {
    id: "faq-item-2",
    question: "How often are the AI tools updated?",
    answer:
      "Our AI tools receive regular updates to incorporate the latest technological advancements.",
  },
  {
    id: "faq-item-3",
    question: "What support is available?",
    answer: "We offer 24/7 support to assist you with any queries or issues.",
  },
];

export default function CyberSentryMarket() {
  const [openFaq, setOpenFaq] = useState({});

  const toggleFaq = (id) => {
    setOpenFaq((prev) => ({ ...prev, [id]: !prev[id] }));
  };

  return (
    <div className="min-h-screen bg-[#050A14] text-slate-100 antialiased rounded-2xl overflow-hidden border border-slate-800/60">
      {/* Top Navbar */}
      <nav className="bg-slate-950/95 border-b border-slate-800 sticky top-0 z-30 backdrop-blur-lg">
        <div className="max-w-7xl mx-auto px-6 py-4 flex items-center justify-between gap-4">
          <a href="#market-top" className="flex items-center gap-3">
            <img
              src={MARKET_LOGO_SRC}
              alt="CYBERSENTRY MARKET"
              className="h-10 w-auto object-contain"
            />
          </a>
          <div className="hidden md:flex items-center gap-8">
            <a href="#features" className="text-slate-400 hover:text-white text-sm font-medium transition-colors">
              Features
            </a>
            <a href="#pricing" className="text-slate-400 hover:text-white text-sm font-medium transition-colors">
              Pricing
            </a>
            <a href="#faq" className="text-slate-400 hover:text-white text-sm font-medium transition-colors">
              FAQ
            </a>
          </div>
          <a
            href={WEBSHOP_URL}
            target="_blank"
            rel="noopener noreferrer"
            className="bg-gradient-to-r from-[#dc2626] to-purple-600 hover:opacity-90 text-white shadow-lg shadow-purple-500/25 px-5 py-2.5 rounded-xl text-sm font-semibold transition-all duration-200 whitespace-nowrap"
          >
            Get Started
          </a>
        </div>
      </nav>

      {/* Hero Section */}
      <section id="market-top" className="bg-[#050A14] relative overflow-hidden">
        <div className="absolute inset-0 overflow-hidden pointer-events-none">
          <div className="absolute -top-40 -right-40 w-80 h-80 bg-gradient-to-br from-[#dc2626] via-purple-500 to-pink-500 rounded-full opacity-20 blur-3xl" />
          <div className="absolute -bottom-40 -left-40 w-80 h-80 bg-gradient-to-tr from-[#dc2626] via-purple-500 to-pink-500 rounded-full opacity-10 blur-3xl" />
        </div>
        <div className="max-w-7xl mx-auto px-6 py-16 lg:py-28 relative">
          <div className="max-w-4xl mx-auto text-center">
            <img
              src={MARKET_LOGO_SRC}
              alt="CyberSentry Market"
              className="w-full max-w-[380px] mx-auto h-auto object-contain mb-8"
            />
            <div className="inline-flex items-center gap-2 px-4 py-2 rounded-full bg-gradient-to-r from-[#dc2626] via-purple-500 to-pink-500 text-white text-sm font-medium mb-8 shadow-lg">
              <Star className="w-4 h-4 fill-current" />
              <span>Trusted by 10,000+ customers</span>
            </div>
            <h1 className="text-4xl sm:text-5xl lg:text-6xl font-bold tracking-tight text-white mb-6 leading-[1.1]">
              Empower Your Business Now
            </h1>
            <p className="text-lg sm:text-xl text-slate-400 mb-10 max-w-2xl mx-auto leading-relaxed font-light">
              Explore essential tools for growth and security in one marketplace.
            </p>
            <div className="flex flex-col sm:flex-row gap-4 justify-center items-center">
              <a
                href={WEBSHOP_URL}
                target="_blank"
                rel="noopener noreferrer"
                className="bg-gradient-to-r from-[#dc2626] to-purple-600 hover:opacity-90 text-white shadow-lg shadow-purple-500/25 px-8 py-4 rounded-xl text-lg font-semibold transition-all duration-200 flex items-center gap-2 group"
              >
                Get Started
                <ArrowRight className="w-5 h-5 transition-transform group-hover:translate-x-1" />
              </a>
              <a
                href="#features"
                className="bg-slate-800 hover:bg-slate-700 text-white border border-slate-700 px-8 py-4 rounded-xl text-lg font-semibold transition-all duration-200"
              >
                Learn More
              </a>
            </div>
            <div className="mt-14 flex flex-wrap justify-center items-center gap-8 opacity-60">
              <span className="text-slate-400 text-sm">Trusted by teams at</span>
              <div className="flex items-center gap-8">
                <div className="text-slate-400 font-semibold text-lg">Acme Inc</div>
                <div className="text-slate-400 font-semibold text-lg">GlobalTech</div>
                <div className="text-slate-400 font-semibold text-lg">StartupXYZ</div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Stats Strip */}
      <section className="bg-black py-10 lg:py-12 border-y border-slate-800/60">
        <div className="max-w-7xl mx-auto px-6 flex flex-wrap justify-center gap-8 lg:gap-16">
          {STATS.map((s) => (
            <div key={s.label} className="text-center px-6">
              <div className="text-2xl sm:text-3xl font-bold text-white">{s.value}</div>
              <div className="text-sm text-slate-400 mt-1">{s.label}</div>
            </div>
          ))}
        </div>
      </section>

      {/* Features */}
      <section id="features" className="bg-slate-900/70 py-20 lg:py-24">
        <div className="max-w-7xl mx-auto px-6">
          <div className="text-center mb-14">
            <h2 className="text-3xl sm:text-4xl lg:text-5xl font-bold tracking-tight text-white mb-4">
              Powerful Features
            </h2>
            <p className="text-slate-400 text-lg max-w-2xl mx-auto">
              Everything you need to succeed
            </p>
          </div>
          {FEATURES.map((feat, idx) => {
            const Icon = feat.icon;
            const reverse = idx % 2 === 1;
            return (
              <div
                key={feat.title}
                className="grid lg:grid-cols-2 gap-10 lg:gap-16 items-center py-10 lg:py-14 border-b border-slate-800 last:border-b-0"
              >
                <div className={reverse ? "lg:order-2" : "lg:order-1"}>
                  <div className="w-12 h-12 bg-gradient-to-br from-[#dc2626] via-purple-500 to-pink-500 rounded-lg flex items-center justify-center mb-5">
                    <Icon className="w-6 h-6 text-white" />
                  </div>
                  <h3 className="text-2xl lg:text-3xl font-bold text-white mb-3">{feat.title}</h3>
                  <p className="text-slate-400 text-lg leading-relaxed mb-5">{feat.description}</p>
                  <ul className="space-y-2.5">
                    {feat.bullets.map((b) => (
                      <li key={b} className="flex items-center gap-3 text-slate-300">
                        <Check className="w-5 h-5 text-emerald-400 shrink-0" />
                        {b}
                      </li>
                    ))}
                  </ul>
                </div>
                <div className={reverse ? "lg:order-1" : "lg:order-2"}>
                  <div className="bg-slate-900/80 border border-slate-700/50 backdrop-blur-xl rounded-xl aspect-video flex items-center justify-center">
                    <div className="w-20 h-20 bg-gradient-to-br from-[#dc2626] via-purple-500 to-pink-500 rounded-xl flex items-center justify-center opacity-70">
                      <Icon className="w-10 h-10 text-white" />
                    </div>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      </section>

      {/* Pricing */}
      <section id="pricing" className="bg-[#050A14] py-20 lg:py-24">
        <div className="max-w-7xl mx-auto px-6">
          <div className="text-center mb-14">
            <div className="inline-flex items-center gap-2 px-4 py-1.5 rounded-full bg-slate-900/80 border border-slate-700/50 text-sm text-slate-300 mb-5">
              <DollarSign className="w-4 h-4" />
              Pricing
            </div>
            <h2 className="text-3xl sm:text-4xl lg:text-5xl font-bold tracking-tight text-white mb-4">
              Simple, transparent pricing
            </h2>
            <p className="text-slate-400 text-lg max-w-2xl mx-auto">
              Choose the plan that works best for you. All plans include our core features.
            </p>
          </div>
          <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-8 max-w-5xl mx-auto items-start">
            {PLANS.map((plan) => (
              <div
                key={plan.title}
                className={`bg-slate-900/80 border backdrop-blur-xl rounded-xl p-8 relative transition-all duration-300 ${
                  plan.popular
                    ? "border-[#dc2626] ring-2 ring-[#dc2626] lg:scale-105 shadow-xl"
                    : "border-slate-700/50 hover:border-purple-500/50 hover:shadow-lg hover:shadow-purple-500/10"
                }`}
              >
                {plan.popular && (
                  <div className="absolute -top-4 left-1/2 -translate-x-1/2">
                    <span className="bg-gradient-to-r from-[#dc2626] via-purple-500 to-pink-500 text-white text-xs font-bold px-4 py-1.5 rounded-full shadow-lg whitespace-nowrap">
                      MOST POPULAR
                    </span>
                  </div>
                )}
                <div className="text-center mb-6">
                  <h3 className="text-xl font-bold text-white mb-2">{plan.title}</h3>
                  <p className="text-slate-400 text-sm">{plan.subtitle}</p>
                </div>
                <ul className="space-y-1 mb-8 border-t border-slate-700/80 pt-6">
                  {plan.items.map((item) => (
                    <li key={item} className="flex items-start gap-3 py-1.5">
                      <Check className="w-5 h-5 text-emerald-400 shrink-0 mt-0.5" />
                      <span className="text-slate-300 text-sm">{item}</span>
                    </li>
                  ))}
                </ul>
                <a
                  href={WEBSHOP_URL}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="block text-center bg-gradient-to-r from-[#dc2626] to-purple-600 hover:opacity-90 text-white shadow-lg shadow-purple-500/25 px-6 py-3.5 rounded-xl font-semibold transition-all duration-200"
                >
                  Get Started
                </a>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Testimonials */}
      <section className="bg-slate-950/80 py-20 lg:py-24 border-t border-slate-800/60">
        <div className="max-w-7xl mx-auto px-6">
          <div className="text-center mb-14">
            <h2 className="text-3xl sm:text-4xl lg:text-5xl font-bold tracking-tight text-white mb-4">
              Loved by thousands
            </h2>
            <p className="text-slate-400 text-lg max-w-2xl mx-auto">
              See what our customers have to say
            </p>
          </div>
          <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6 lg:gap-8">
            {TESTIMONIALS.map((item) => (
              <div
                key={item.author}
                className="bg-slate-900/80 border border-slate-700/50 backdrop-blur-xl rounded-xl p-8 hover:border-purple-500/50 hover:shadow-lg hover:shadow-purple-500/10 transition-all duration-300"
              >
                <div className="flex gap-1 mb-6">
                  {[0, 1, 2, 3, 4].map((i) => (
                    <Star key={i} className="w-5 h-5 text-yellow-400 fill-current" />
                  ))}
                </div>
                <blockquote className="text-white text-lg mb-8 leading-relaxed">
                  {item.quote}
                </blockquote>
                <div className="flex items-center gap-4">
                  <div className="w-12 h-12 bg-gradient-to-br from-[#dc2626] via-purple-500 to-pink-500 rounded-full flex items-center justify-center text-white font-bold text-lg shrink-0">
                    {item.initial}
                  </div>
                  <div>
                    <div className="font-semibold text-white">{item.author}</div>
                    <div className="text-sm text-slate-400">{item.role}</div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* FAQ */}
      <section id="faq" className="bg-slate-900/70 py-20 lg:py-24">
        <div className="max-w-3xl mx-auto px-6">
          <div className="text-center mb-14">
            <h2 className="text-3xl sm:text-4xl font-bold tracking-tight text-white mb-4">
              Frequently Asked Questions
            </h2>
            <p className="text-slate-400 text-lg">
              Everything you need to know about our products and services
            </p>
          </div>
          <div className="space-y-4">
            {FAQS.map((faq) => {
              const isOpen = !!openFaq[faq.id];
              return (
                <div
                  key={faq.id}
                  className="bg-slate-900/80 border border-slate-700/50 backdrop-blur-xl rounded-xl overflow-hidden"
                >
                  <button
                    type="button"
                    onClick={() => toggleFaq(faq.id)}
                    aria-expanded={isOpen}
                    className="w-full px-6 py-5 text-left flex items-center justify-between gap-4 text-white font-medium hover:bg-slate-800/40 transition-colors"
                  >
                    <span>{faq.question}</span>
                    <ChevronDown
                      className={`w-5 h-5 shrink-0 transition-transform duration-200 ${
                        isOpen ? "rotate-180" : ""
                      }`}
                    />
                  </button>
                  {isOpen && (
                    <div className="px-6 pb-5">
                      <p className="text-slate-400 leading-relaxed">{faq.answer}</p>
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* Bottom CTA */}
      <section className="bg-black py-20 lg:py-24 relative overflow-hidden">
        <div className="absolute inset-0 pointer-events-none">
          <div className="absolute inset-0 bg-gradient-to-br from-[#dc2626] via-purple-500 to-pink-500 opacity-20" />
          <div className="absolute top-0 left-1/2 -translate-x-1/2 w-[700px] h-[700px] bg-gradient-to-b from-[#dc2626] via-purple-500 to-pink-500 rounded-full opacity-10 blur-3xl" />
        </div>
        <div className="max-w-4xl mx-auto px-6 text-center relative">
          <h2 className="text-3xl sm:text-4xl lg:text-5xl font-bold text-white mb-6 leading-tight">
            Transform Your Business Today
          </h2>
          <p className="text-lg lg:text-xl text-slate-300 mb-10 max-w-2xl mx-auto">
            Join thousands of satisfied customers worldwide.
          </p>
          <a
            href={WEBSHOP_URL}
            target="_blank"
            rel="noopener noreferrer"
            className="inline-flex items-center gap-3 bg-white text-slate-900 px-8 py-4 rounded-xl text-lg font-semibold hover:bg-slate-100 transition-all duration-200 shadow-xl group"
          >
            Start Now
            <ArrowRight className="w-5 h-5 transition-transform group-hover:translate-x-1" />
          </a>
        </div>
      </section>

      {/* Footer */}
      <footer className="bg-black border-t border-slate-800 py-10">
        <div className="max-w-7xl mx-auto px-6 flex flex-col md:flex-row items-center justify-between gap-6">
          <span className="text-lg font-semibold text-white">CYBERSENTRY MARKET</span>
          <div className="flex flex-wrap items-center justify-center gap-8">
            <a
              href={WEBSHOP_URL}
              target="_blank"
              rel="noopener noreferrer"
              className="text-slate-400 hover:text-white text-sm transition-colors"
            >
              Products
            </a>
            <a href="#features" className="text-slate-400 hover:text-white text-sm transition-colors">
              Features
            </a>
            <a href="#pricing" className="text-slate-400 hover:text-white text-sm transition-colors">
              Pricing
            </a>
            <a href="#faq" className="text-slate-400 hover:text-white text-sm transition-colors">
              FAQ
            </a>
          </div>
          <p className="text-slate-500 text-sm">
            © 2026 CYBERSENTRY MARKET. All rights reserved.
          </p>
        </div>
      </footer>
    </div>
  );
}

"use client";

import { motion } from "framer-motion";
import { ReactNode } from "react";

interface ButtonProps {
  children: ReactNode;
  variant?: "primary" | "secondary" | "outline" | "danger";
  size?: "sm" | "md" | "lg";
  disabled?: boolean;
  loading?: boolean;
  onClick?: () => void;
  className?: string;
}

export function Button({
  children,
  variant = "primary",
  size = "md",
  disabled = false,
  loading = false,
  onClick,
  className = "",
}: ButtonProps) {
  const variants = {
    primary: "bg-gradient-to-r from-purple-600 to-pink-600 text-white hover:shadow-lg hover:shadow-purple-500/50",
    secondary: "bg-slate-700 text-white hover:bg-slate-600",
    outline: "border border-slate-500 text-slate-300 hover:bg-slate-800",
    danger: "bg-red-600 text-white hover:bg-red-700",
  };

  const sizes = {
    sm: "px-3 py-1.5 text-sm",
    md: "px-4 py-2.5 text-base",
    lg: "px-6 py-3 text-lg",
  };

  return (
    <motion.button
      whileHover={{ scale: disabled ? 1 : 1.02 }}
      whileTap={{ scale: disabled ? 1 : 0.98 }}
      disabled={disabled || loading}
      onClick={onClick}
      className={`
        ${variants[variant]} ${sizes[size]}
        rounded-lg font-semibold transition-all duration-300
        disabled:opacity-50 disabled:cursor-not-allowed
        ${className}
      `}
    >
      {loading ? (
        <motion.span animate={{ rotate: 360 }} transition={{ duration: 1, repeat: Infinity }}>
          ⏳
        </motion.span>
      ) : (
        children
      )}
    </motion.button>
  );
}

interface CardProps {
  children: ReactNode;
  className?: string;
  hover?: boolean;
}

export function Card({ children, className = "", hover = true }: CardProps) {
  return (
    <motion.div
      whileHover={hover ? { y: -5 } : {}}
      className={`
        bg-slate-900/60 backdrop-blur-xl border border-slate-700/50
        rounded-xl p-6 shadow-lg
        ${className}
      `}
    >
      {children}
    </motion.div>
  );
}

interface InputProps {
  placeholder?: string;
  value?: string;
  onChange?: (e: React.ChangeEvent<HTMLInputElement>) => void;
  type?: string;
  label?: string;
  error?: string;
  icon?: ReactNode;
}

export function Input({ placeholder, value, onChange, type = "text", label, error, icon }: InputProps) {
  return (
    <div className="space-y-2">
      {label && <label className="block text-sm font-semibold text-slate-300">{label}</label>}
      <div className="relative">
        {icon && <div className="absolute left-3 top-3 text-slate-400">{icon}</div>}
        <input
          type={type}
          placeholder={placeholder}
          value={value}
          onChange={onChange}
          className={`
            w-full px-4 py-2.5 ${icon ? "pl-10" : ""}
            bg-slate-800/50 border rounded-lg
            text-slate-100 placeholder-slate-500
            focus:outline-none focus:ring-2 focus:ring-purple-500
            transition-all duration-300
            ${error ? "border-red-500" : "border-slate-700/50"}
          `}
        />
      </div>
      {error && <p className="text-xs text-red-400">{error}</p>}
    </div>
  );
}

interface BadgeProps {
  children: ReactNode;
  variant?: "success" | "warning" | "danger" | "info";
}

export function Badge({ children, variant = "info" }: BadgeProps) {
  const variants = {
    success: "bg-green-500/20 text-green-300",
    warning: "bg-yellow-500/20 text-yellow-300",
    danger: "bg-red-500/20 text-red-300",
    info: "bg-blue-500/20 text-blue-300",
  };

  return (
    <span className={`px-3 py-1 rounded-full text-xs font-semibold ${variants[variant]}`}>
      {children}
    </span>
  );
}

interface StatProps {
  label: string;
  value: string | number;
  icon?: string;
  trend?: "up" | "down";
  trendValue?: string;
}

export function Stat({ label, value, icon, trend, trendValue }: StatProps) {
  return (
    <motion.div
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      className="
        bg-slate-900/60 backdrop-blur-xl border border-slate-700/50
        rounded-xl p-6 space-y-2
      "
    >
      <p className="text-slate-400 text-sm font-medium">{label}</p>
      <div className="flex items-end justify-between">
        <div>
          <p className="text-3xl font-bold bg-gradient-to-r from-purple-400 to-pink-400 bg-clip-text text-transparent">
            {value}
          </p>
          {trendValue && (
            <p className={`text-sm font-semibold ${trend === "up" ? "text-green-400" : "text-red-400"}`}>
              {trend === "up" ? "↑" : "↓"} {trendValue}
            </p>
          )}
        </div>
        {icon && <span className="text-3xl opacity-50">{icon}</span>}
      </div>
    </motion.div>
  );
}
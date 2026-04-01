"use client";

import { motion } from "framer-motion";
import { ReactNode } from "react";

interface DataTableProps {
  columns: {
    key: string;
    label: string;
    render?: (value: any) => ReactNode;
  }[];
  data: Record<string, any>[];
  loading?: boolean;
}

export function DataTable({ columns, data, loading }: DataTableProps) {
  if (loading) {
    return (
      <div className="space-y-4">
        {[1, 2, 3].map((i) => (
          <motion.div
            key={i}
            animate={{ opacity: [0.5, 1, 0.5] }}
            transition={{ duration: 1.5, repeat: Infinity }}
            className="h-12 bg-slate-800/30 rounded-lg"
          />
        ))}
      </div>
    );
  }

  return (
    <div className="overflow-x-auto rounded-lg border border-slate-700/50 bg-slate-900/30 backdrop-blur">
      <table className="w-full text-sm">
        <thead className="border-b border-slate-700/50 bg-slate-900/50">
          <tr>
            {columns.map((col) => (
              <th key={col.key} className="px-4 py-3 text-left font-semibold text-slate-300">
                {col.label}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {data.map((row, idx) => (
            <motion.tr
              key={idx}
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              transition={{ delay: idx * 0.05 }}
              className="border-b border-slate-700/30 hover:bg-slate-800/30 transition-colors"
            >
              {columns.map((col) => (
                <td key={col.key} className="px-4 py-3 text-slate-300">
                  {col.render ? col.render(row[col.key]) : row[col.key]}
                </td>
              ))}
            </motion.tr>
          ))}
        </tbody>
      </table>
      {data.length === 0 && (
        <div className="text-center py-8 text-slate-500">
          Aucune donnée disponible
        </div>
      )}
    </div>
  );
}
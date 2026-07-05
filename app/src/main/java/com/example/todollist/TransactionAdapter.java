package com.example.todollist;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private List<Transaction> transactions;
    private OnTransactionClickListener listener;

    public interface OnTransactionClickListener {
        void onTransactionLongClick(Transaction transaction);
        void onTransactionClick(Transaction transaction);
    }

    public TransactionAdapter(List<Transaction> transactions, OnTransactionClickListener listener) {
        this.transactions = transactions;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction transaction = transactions.get(position);
        holder.tvTitle.setText(transaction.getTitle());
        holder.tvDate.setText(transaction.getDate());
        
        String amountText = (transaction.isIncome() ? "+ " : "- ") + "Rp " + String.format("%,.0f", transaction.getAmount());
        holder.tvAmount.setText(amountText);
        holder.tvAmount.setTextColor(transaction.isIncome() ? 
                holder.itemView.getContext().getResources().getColor(R.color.income_green) : 
                holder.itemView.getContext().getResources().getColor(R.color.expense_red));
        
        // Simple logic for icon (can be improved with real categories)
        holder.ivIcon.setImageResource(transaction.isIncome() ? 
                android.R.drawable.ic_input_add : android.R.drawable.ic_delete);
        holder.ivIcon.setColorFilter(transaction.isIncome() ? 
                holder.itemView.getContext().getResources().getColor(R.color.income_green) : 
                holder.itemView.getContext().getResources().getColor(R.color.expense_red));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTransactionClick(transaction);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onTransactionLongClick(transaction);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDate, tvAmount;
        ImageView ivIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTransactionTitle);
            tvDate = itemView.findViewById(R.id.tvTransactionDate);
            tvAmount = itemView.findViewById(R.id.tvTransactionAmount);
            ivIcon = itemView.findViewById(R.id.ivTransactionIcon);
        }
    }
}
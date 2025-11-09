#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Flight Data Analysis Script
Reads flight data from CSV, analyzes prices by airline, and creates graphs.
"""

import pandas as pd
import matplotlib.pyplot as plt
import seaborn as sns
import numpy as np
import os
import sys
from datetime import datetime
import re

# Set style for better-looking graphs
sns.set_style("whitegrid")
plt.rcParams['figure.figsize'] = (12, 8)
plt.rcParams['font.size'] = 10

# Enable Turkish characters
plt.rcParams['font.family'] = 'DejaVu Sans'

def read_flight_data(csv_file='flight_data.csv'):
    """
    Read flight data from CSV file.
    
    Args:
        csv_file: Path to the CSV file
        
    Returns:
        DataFrame with flight data
    """
    if not os.path.exists(csv_file):
        print(f"Error: CSV file '{csv_file}' not found!")
        print("Please run the test first to generate the CSV file.")
        sys.exit(1)
    
    try:
        # Read CSV with Turkish column names
        df = pd.read_csv(csv_file, encoding='utf-8')
        print(f"Successfully read {len(df)} flights from {csv_file}")
        return df
    except Exception as e:
        print(f"Error reading CSV file: {e}")
        sys.exit(1)

def clean_price_data(df):
    """
    Clean and convert price data to numeric.
    
    Args:
        df: DataFrame with flight data
        
    Returns:
        DataFrame with cleaned price data
    """
    # Clean price column - remove any non-numeric characters except decimal point
    df['Fiyat'] = df['Fiyat'].astype(str)
    df['Fiyat'] = df['Fiyat'].str.replace('[^0-9.]', '', regex=True)
    df['Fiyat'] = df['Fiyat'].replace('', np.nan)
    df['Fiyat'] = pd.to_numeric(df['Fiyat'], errors='coerce')
    
    # Remove rows with missing prices
    df = df.dropna(subset=['Fiyat'])
    
    return df

def parse_departure_time(time_str):
    """
    Parse departure time string to hour (0-23).
    
    Args:
        time_str: Time string in format "HH:mm" or "H:mm"
        
    Returns:
        Hour as integer (0-23) or None if parsing fails
    """
    if pd.isna(time_str) or time_str == '' or time_str is None:
        return None
    
    try:
        # Remove whitespace
        time_str = str(time_str).strip()
        
        # Try to extract time pattern (HH:mm or H:mm)
        pattern = r'(\d{1,2}):(\d{2})'
        match = re.search(pattern, time_str)
        
        if match:
            hour = int(match.group(1))
            minute = int(match.group(2))
            
            # Validate hour and minute
            if 0 <= hour <= 23 and 0 <= minute <= 59:
                return hour
            else:
                return None
        else:
            return None
    except Exception as e:
        return None

def create_time_period(hour):
    """
    Convert hour to time period label.
    
    Args:
        hour: Hour as integer (0-23)
        
    Returns:
        Time period label
    """
    if hour is None:
        return 'Bilinmiyor'
    
    if 0 <= hour < 6:
        return '00:00-06:00 (Gece)'
    elif 6 <= hour < 12:
        return '06:00-12:00 (Sabah)'
    elif 12 <= hour < 18:
        return '12:00-18:00 (Öğleden Sonra)'
    else:  # 18 <= hour < 24
        return '18:00-24:00 (Akşam)'

def create_detailed_time_period(hour):
    """
    Convert hour to detailed time period label (3-hour intervals).
    
    Args:
        hour: Hour as integer (0-23)
        
    Returns:
        Detailed time period label
    """
    if hour is None:
        return 'Bilinmiyor'
    
    if 0 <= hour < 3:
        return '00:00-03:00'
    elif 3 <= hour < 6:
        return '03:00-06:00'
    elif 6 <= hour < 9:
        return '06:00-09:00'
    elif 9 <= hour < 12:
        return '09:00-12:00'
    elif 12 <= hour < 15:
        return '12:00-15:00'
    elif 15 <= hour < 18:
        return '15:00-18:00'
    elif 18 <= hour < 21:
        return '18:00-21:00'
    else:  # 21 <= hour < 24
        return '21:00-24:00'

def analyze_prices_by_airline(df):
    """
    Analyze prices by airline.
    
    Args:
        df: DataFrame with flight data
        
    Returns:
        Dictionary with analysis results
    """
    # Clean airline names (remove extra spaces)
    df['Havayolu Adı'] = df['Havayolu Adı'].str.strip()
    
    # Group by airline
    airline_stats = df.groupby('Havayolu Adı')['Fiyat'].agg([
        ('count', 'count'),
        ('mean', 'mean'),
        ('median', 'median'),
        ('min', 'min'),
        ('max', 'max'),
        ('std', 'std')
    ]).round(2)
    
    # Sort by mean price
    airline_stats = airline_stats.sort_values('mean', ascending=True)
    
    return airline_stats

def print_analysis_results(airline_stats, df):
    """
    Print analysis results to console.
    
    Args:
        airline_stats: DataFrame with airline statistics
        df: Original DataFrame with flight data
    """
    print("\n" + "="*80)
    print("FLIGHT PRICE ANALYSIS BY AIRLINE")
    print("="*80)
    print(f"\nTotal number of flights: {len(df)}")
    print(f"Number of airlines: {len(airline_stats)}")
    print(f"\nOverall statistics:")
    print(f"  Average price: {df['Fiyat'].mean():.2f} TRY")
    print(f"  Median price: {df['Fiyat'].median():.2f} TRY")
    print(f"  Minimum price: {df['Fiyat'].min():.2f} TRY")
    print(f"  Maximum price: {df['Fiyat'].max():.2f} TRY")
    print(f"  Standard deviation: {df['Fiyat'].std():.2f} TRY")
    
    print("\n" + "-"*80)
    print("PRICE ANALYSIS BY AIRLINE")
    print("-"*80)
    print(airline_stats.to_string())
    print("\n")

def create_price_analysis_graphs(df, airline_stats):
    """
    Create graphs for price analysis.
    
    Args:
        df: DataFrame with flight data
        airline_stats: DataFrame with airline statistics
    """
    # Create output directory for graphs
    output_dir = 'flight_analysis_graphs'
    os.makedirs(output_dir, exist_ok=True)
    
    # 1. Bar chart: Average price by airline
    plt.figure(figsize=(14, 8))
    airline_stats_sorted = airline_stats.sort_values('mean', ascending=True)
    colors = sns.color_palette("husl", len(airline_stats_sorted))
    bars = plt.barh(range(len(airline_stats_sorted)), airline_stats_sorted['mean'], color=colors)
    plt.yticks(range(len(airline_stats_sorted)), airline_stats_sorted.index)
    plt.xlabel('Average Price (TRY)', fontsize=12, fontweight='bold')
    plt.ylabel('Airline', fontsize=12, fontweight='bold')
    plt.title('Average Flight Price by Airline', fontsize=14, fontweight='bold', pad=20)
    plt.grid(axis='x', alpha=0.3)
    
    # Add value labels on bars
    for i, (idx, row) in enumerate(airline_stats_sorted.iterrows()):
        plt.text(row['mean'] + 10, i, f'{row["mean"]:.2f} TRY', 
                va='center', fontsize=9)
    
    plt.tight_layout()
    plt.savefig(f'{output_dir}/average_price_by_airline.png', dpi=300, bbox_inches='tight')
    print(f"Saved graph: {output_dir}/average_price_by_airline.png")
    plt.close()
    
    # 2. Box plot: Price distribution by airline
    plt.figure(figsize=(14, 8))
    # Sort airlines by median price for better visualization
    airline_order = df.groupby('Havayolu Adı')['Fiyat'].median().sort_values().index
    df_sorted = df.copy()
    df_sorted['Havayolu Adı'] = pd.Categorical(df_sorted['Havayolu Adı'], categories=airline_order, ordered=True)
    df_sorted = df_sorted.sort_values('Havayolu Adı')
    
    sns.boxplot(data=df_sorted, x='Havayolu Adı', y='Fiyat', palette='husl')
    plt.xlabel('Airline', fontsize=12, fontweight='bold')
    plt.ylabel('Price (TRY)', fontsize=12, fontweight='bold')
    plt.title('Flight Price Distribution by Airline', fontsize=14, fontweight='bold', pad=20)
    plt.xticks(rotation=45, ha='right')
    plt.grid(axis='y', alpha=0.3)
    plt.tight_layout()
    plt.savefig(f'{output_dir}/price_distribution_by_airline.png', dpi=300, bbox_inches='tight')
    print(f"Saved graph: {output_dir}/price_distribution_by_airline.png")
    plt.close()
    
    # 3. Violin plot: Price distribution by airline (shows density)
    plt.figure(figsize=(14, 8))
    sns.violinplot(data=df_sorted, x='Havayolu Adı', y='Fiyat', palette='husl')
    plt.xlabel('Airline', fontsize=12, fontweight='bold')
    plt.ylabel('Price (TRY)', fontsize=12, fontweight='bold')
    plt.title('Flight Price Distribution (Density) by Airline', fontsize=14, fontweight='bold', pad=20)
    plt.xticks(rotation=45, ha='right')
    plt.grid(axis='y', alpha=0.3)
    plt.tight_layout()
    plt.savefig(f'{output_dir}/price_density_by_airline.png', dpi=300, bbox_inches='tight')
    print(f"Saved graph: {output_dir}/price_density_by_airline.png")
    plt.close()
    
    # 4. Count and average price combined chart
    fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(16, 8))
    
    # Count of flights by airline
    flight_counts = df['Havayolu Adı'].value_counts().sort_values(ascending=True)
    colors1 = sns.color_palette("pastel", len(flight_counts))
    ax1.barh(range(len(flight_counts)), flight_counts.values, color=colors1)
    ax1.set_yticks(range(len(flight_counts)))
    ax1.set_yticklabels(flight_counts.index)
    ax1.set_xlabel('Number of Flights', fontsize=12, fontweight='bold')
    ax1.set_title('Number of Flights by Airline', fontsize=12, fontweight='bold')
    ax1.grid(axis='x', alpha=0.3)
    
    # Add value labels
    for i, v in enumerate(flight_counts.values):
        ax1.text(v + 0.5, i, str(v), va='center', fontsize=9)
    
    # Average price by airline
    colors2 = sns.color_palette("husl", len(airline_stats_sorted))
    ax2.barh(range(len(airline_stats_sorted)), airline_stats_sorted['mean'], color=colors2)
    ax2.set_yticks(range(len(airline_stats_sorted)))
    ax2.set_yticklabels(airline_stats_sorted.index)
    ax2.set_xlabel('Average Price (TRY)', fontsize=12, fontweight='bold')
    ax2.set_title('Average Price by Airline', fontsize=12, fontweight='bold')
    ax2.grid(axis='x', alpha=0.3)
    
    # Add value labels
    for i, (idx, row) in enumerate(airline_stats_sorted.iterrows()):
        ax2.text(row['mean'] + 10, i, f'{row["mean"]:.2f}', va='center', fontsize=9)
    
    plt.suptitle('Flight Analysis: Count and Average Price by Airline', 
                 fontsize=14, fontweight='bold', y=1.02)
    plt.tight_layout()
    plt.savefig(f'{output_dir}/count_and_price_by_airline.png', dpi=300, bbox_inches='tight')
    print(f"Saved graph: {output_dir}/count_and_price_by_airline.png")
    plt.close()
    
    # 5. Statistical summary table as image
    fig, ax = plt.subplots(figsize=(12, 8))
    ax.axis('tight')
    ax.axis('off')
    
    # Prepare table data
    table_data = []
    for idx, row in airline_stats_sorted.iterrows():
        table_data.append([
            idx,
            int(row['count']),
            f"{row['mean']:.2f}",
            f"{row['median']:.2f}",
            f"{row['min']:.2f}",
            f"{row['max']:.2f}",
            f"{row['std']:.2f}"
        ])
    
    table = ax.table(cellText=table_data,
                    colLabels=['Airline', 'Count', 'Mean', 'Median', 'Min', 'Max', 'Std Dev'],
                    cellLoc='center',
                    loc='center',
                    colWidths=[0.25, 0.1, 0.12, 0.12, 0.12, 0.12, 0.12])
    
    table.auto_set_font_size(False)
    table.set_fontsize(9)
    table.scale(1, 2)
    
    # Style header
    for i in range(7):
        table[(0, i)].set_facecolor('#4CAF50')
        table[(0, i)].set_text_props(weight='bold', color='white')
    
    # Alternate row colors
    for i in range(1, len(table_data) + 1):
        if i % 2 == 0:
            for j in range(7):
                table[(i, j)].set_facecolor('#f0f0f0')
    
    plt.title('Price Statistics by Airline', fontsize=14, fontweight='bold', pad=20)
    plt.savefig(f'{output_dir}/price_statistics_table.png', dpi=300, bbox_inches='tight')
    print(f"Saved graph: {output_dir}/price_statistics_table.png")
    plt.close()
    
    print(f"\nAll graphs saved to '{output_dir}' directory")

def create_price_heatmap_by_time(df, output_dir='flight_analysis_graphs'):
    """
    Create heatmap showing price distribution across different time periods.
    
    Args:
        df: DataFrame with flight data
        output_dir: Output directory for graphs
    """
    # Parse departure times
    df['DepartureHour'] = df['Kalkış Saati'].apply(parse_departure_time)
    
    # Remove rows with invalid departure times
    df_time = df[df['DepartureHour'].notna()].copy()
    
    if len(df_time) == 0:
        print("Warning: No valid departure times found. Skipping heatmap creation.")
        return
    
    # Create time periods (both detailed and general)
    df_time['TimePeriod'] = df_time['DepartureHour'].apply(create_time_period)
    df_time['DetailedTimePeriod'] = df_time['DepartureHour'].apply(create_detailed_time_period)
    
    # Clean airline names
    df_time['Havayolu Adı'] = df_time['Havayolu Adı'].str.strip()
    
    # Remove rows with missing airline names
    df_time = df_time[df_time['Havayolu Adı'].notna() & (df_time['Havayolu Adı'] != '')]
    
    if len(df_time) == 0:
        print("Warning: No valid airline data found. Skipping heatmap creation.")
        return
    
    # Create output directory
    os.makedirs(output_dir, exist_ok=True)
    
    # 1. Heatmap with 4 time periods (6-hour intervals)
    print("Creating heatmap: Price by Airline and Time Period (6-hour intervals)...")
    pivot_table_4h = df_time.pivot_table(
        values='Fiyat',
        index='Havayolu Adı',
        columns='TimePeriod',
        aggfunc='mean'
    )
    
    # Sort airlines by average price
    airline_avg_price = df_time.groupby('Havayolu Adı')['Fiyat'].mean().sort_values()
    pivot_table_4h = pivot_table_4h.reindex(airline_avg_price.index)
    
    # Define time period order
    time_period_order = [
        '00:00-06:00 (Gece)',
        '06:00-12:00 (Sabah)',
        '12:00-18:00 (Öğleden Sonra)',
        '18:00-24:00 (Akşam)'
    ]
    
    # Reorder columns
    available_columns = [col for col in time_period_order if col in pivot_table_4h.columns]
    pivot_table_4h = pivot_table_4h[available_columns]
    
    if not pivot_table_4h.empty:
        plt.figure(figsize=(12, max(8, len(pivot_table_4h) * 0.5)))
        sns.heatmap(
            pivot_table_4h,
            annot=True,
            fmt='.0f',
            cmap='YlOrRd',
            cbar_kws={'label': 'Ortalama Fiyat (TRY)'},
            linewidths=0.5,
            linecolor='gray',
            annot_kws={'size': 9}
        )
        plt.title('Fiyat Dağılımı: Havayolu ve Zaman Dilimi (6 Saatlik Aralıklar)', 
                 fontsize=14, fontweight='bold', pad=20)
        plt.xlabel('Zaman Dilimi', fontsize=12, fontweight='bold')
        plt.ylabel('Havayolu', fontsize=12, fontweight='bold')
        plt.xticks(rotation=45, ha='right')
        plt.yticks(rotation=0)
        plt.tight_layout()
        plt.savefig(f'{output_dir}/price_heatmap_time_periods.png', dpi=300, bbox_inches='tight')
        print(f"Saved graph: {output_dir}/price_heatmap_time_periods.png")
        plt.close()
    
    # 2. Heatmap with detailed time periods (3-hour intervals)
    print("Creating heatmap: Price by Airline and Time Period (3-hour intervals)...")
    pivot_table_3h = df_time.pivot_table(
        values='Fiyat',
        index='Havayolu Adı',
        columns='DetailedTimePeriod',
        aggfunc='mean'
    )
    
    # Sort airlines by average price
    pivot_table_3h = pivot_table_3h.reindex(airline_avg_price.index)
    
    # Define detailed time period order
    detailed_time_period_order = [
        '00:00-03:00',
        '03:00-06:00',
        '06:00-09:00',
        '09:00-12:00',
        '12:00-15:00',
        '15:00-18:00',
        '18:00-21:00',
        '21:00-24:00'
    ]
    
    # Reorder columns
    available_columns_detailed = [col for col in detailed_time_period_order if col in pivot_table_3h.columns]
    pivot_table_3h = pivot_table_3h[available_columns_detailed]
    
    if not pivot_table_3h.empty:
        plt.figure(figsize=(14, max(8, len(pivot_table_3h) * 0.5)))
        sns.heatmap(
            pivot_table_3h,
            annot=True,
            fmt='.0f',
            cmap='YlOrRd',
            cbar_kws={'label': 'Ortalama Fiyat (TRY)'},
            linewidths=0.5,
            linecolor='gray',
            annot_kws={'size': 8}
        )
        plt.title('Fiyat Dağılımı: Havayolu ve Zaman Dilimi (3 Saatlik Aralıklar)', 
                 fontsize=14, fontweight='bold', pad=20)
        plt.xlabel('Zaman Dilimi', fontsize=12, fontweight='bold')
        plt.ylabel('Havayolu', fontsize=12, fontweight='bold')
        plt.xticks(rotation=45, ha='right')
        plt.yticks(rotation=0)
        plt.tight_layout()
        plt.savefig(f'{output_dir}/price_heatmap_detailed_time_periods.png', dpi=300, bbox_inches='tight')
        print(f"Saved graph: {output_dir}/price_heatmap_detailed_time_periods.png")
        plt.close()
    
    # 3. Heatmap showing count of flights (not just average price)
    print("Creating heatmap: Flight Count by Airline and Time Period...")
    pivot_table_count = df_time.pivot_table(
        values='Fiyat',
        index='Havayolu Adı',
        columns='TimePeriod',
        aggfunc='count'
    )
    
    # Sort airlines
    pivot_table_count = pivot_table_count.reindex(airline_avg_price.index)
    
    # Reorder columns
    available_columns_count = [col for col in time_period_order if col in pivot_table_count.columns]
    pivot_table_count = pivot_table_count[available_columns_count]
    
    if not pivot_table_count.empty:
        plt.figure(figsize=(12, max(8, len(pivot_table_count) * 0.5)))
        sns.heatmap(
            pivot_table_count,
            annot=True,
            fmt='d',
            cmap='Blues',
            cbar_kws={'label': 'Uçuş Sayısı'},
            linewidths=0.5,
            linecolor='gray',
            annot_kws={'size': 9}
        )
        plt.title('Uçuş Sayısı: Havayolu ve Zaman Dilimi', 
                 fontsize=14, fontweight='bold', pad=20)
        plt.xlabel('Zaman Dilimi', fontsize=12, fontweight='bold')
        plt.ylabel('Havayolu', fontsize=12, fontweight='bold')
        plt.xticks(rotation=45, ha='right')
        plt.yticks(rotation=0)
        plt.tight_layout()
        plt.savefig(f'{output_dir}/flight_count_heatmap_time_periods.png', dpi=300, bbox_inches='tight')
        print(f"Saved graph: {output_dir}/flight_count_heatmap_time_periods.png")
        plt.close()
    
    # 4. Combined analysis: Show both average price and count
    print("Creating combined heatmap: Average Price with Flight Count annotations...")
    
    # Create a pivot table with mean prices
    pivot_mean = df_time.pivot_table(
        values='Fiyat',
        index='Havayolu Adı',
        columns='TimePeriod',
        aggfunc='mean'
    )
    
    # Create a pivot table with counts
    pivot_count = df_time.pivot_table(
        values='Fiyat',
        index='Havayolu Adı',
        columns='TimePeriod',
        aggfunc='count'
    )
    
    # Sort airlines
    pivot_mean = pivot_mean.reindex(airline_avg_price.index)
    pivot_count = pivot_count.reindex(airline_avg_price.index)
    
    # Reorder columns
    available_cols = [col for col in time_period_order if col in pivot_mean.columns]
    pivot_mean = pivot_mean[available_cols]
    pivot_count = pivot_count[available_cols]
    
    if not pivot_mean.empty:
        plt.figure(figsize=(12, max(8, len(pivot_mean) * 0.5)))
        
        # Create heatmap with price colors
        ax = sns.heatmap(
            pivot_mean,
            annot=False,
            fmt='.0f',
            cmap='YlOrRd',
            cbar_kws={'label': 'Ortalama Fiyat (TRY)'},
            linewidths=0.5,
            linecolor='gray'
        )
        
        # Add count annotations
        for i in range(len(pivot_mean.index)):
            for j in range(len(pivot_mean.columns)):
                price_val = pivot_mean.iloc[i, j]
                count_val = pivot_count.iloc[i, j]
                
                if not pd.isna(price_val) and not pd.isna(count_val):
                    # Show price and count
                    text = f'{int(price_val)}\n(n={int(count_val)})'
                    ax.text(j + 0.5, i + 0.5, text,
                           ha='center', va='center',
                           fontsize=8, fontweight='bold',
                           color='black' if price_val < pivot_mean.values[~pd.isna(pivot_mean.values)].mean() else 'white')
        
        plt.title('Fiyat Dağılımı ve Uçuş Sayısı: Havayolu ve Zaman Dilimi\n(Ortalama Fiyat + Uçuş Sayısı)', 
                 fontsize=14, fontweight='bold', pad=20)
        plt.xlabel('Zaman Dilimi', fontsize=12, fontweight='bold')
        plt.ylabel('Havayolu', fontsize=12, fontweight='bold')
        plt.xticks(rotation=45, ha='right')
        plt.yticks(rotation=0)
        plt.tight_layout()
        plt.savefig(f'{output_dir}/price_heatmap_with_counts.png', dpi=300, bbox_inches='tight')
        print(f"Saved graph: {output_dir}/price_heatmap_with_counts.png")
        plt.close()
    
    print(f"Heatmap graphs saved to '{output_dir}' directory")

def main():
    """Main function to run the analysis."""
    print("="*80)
    print("FLIGHT DATA ANALYSIS")
    print("="*80)
    
    # Read flight data
    df = read_flight_data()
    
    # Clean price data
    df = clean_price_data(df)
    
    if len(df) == 0:
        print("Error: No valid flight data found after cleaning!")
        sys.exit(1)
    
    # Analyze prices by airline
    airline_stats = analyze_prices_by_airline(df)
    
    # Print analysis results
    print_analysis_results(airline_stats, df)
    
    # Create graphs
    print("Creating graphs...")
    create_price_analysis_graphs(df, airline_stats)
    
    # Create heatmaps
    print("\nCreating heatmaps...")
    create_price_heatmap_by_time(df)
    
    # Save analysis results to CSV
    output_csv = 'airline_price_analysis.csv'
    airline_stats.to_csv(output_csv, encoding='utf-8')
    print(f"\nAnalysis results saved to: {output_csv}")
    
    print("\n" + "="*80)
    print("ANALYSIS COMPLETE!")
    print("="*80)

if __name__ == "__main__":
    main()


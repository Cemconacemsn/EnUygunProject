#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Flight Results Comparison Script
Compares flight search results from different dates and routes.
"""

import json
import os
import sys
import glob
from datetime import datetime
from typing import List, Dict, Any
import pandas as pd
import matplotlib.pyplot as plt
import seaborn as sns

# Set style for better-looking graphs
sns.set_style("whitegrid")
plt.rcParams['figure.figsize'] = (14, 8)
plt.rcParams['font.size'] = 10

def load_json_files(pattern='flight_results_*.json'):
    """
    Load all flight result JSON files matching the pattern.
    
    Args:
        pattern: File pattern to match
        
    Returns:
        List of loaded JSON data
    """
    json_files = glob.glob(pattern)
    
    if not json_files:
        print(f"No JSON files found matching pattern: {pattern}")
        return []
    
    results = []
    for json_file in json_files:
        try:
            with open(json_file, 'r', encoding='utf-8') as f:
                data = json.load(f)
                data['_filename'] = json_file
                results.append(data)
            print(f"Loaded: {json_file}")
        except Exception as e:
            print(f"Error loading {json_file}: {e}")
    
    return results

def compare_all_results(results: List[Dict[str, Any]]):
    """
    Compare all flight search results.
    
    Args:
        results: List of flight result dictionaries
        
    Returns:
        Comparison summary
    """
    if len(results) < 2:
        print("Need at least 2 results to compare")
        return None
    
    comparison = {
        'total_searches': len(results),
        'routes': [],
        'cheapest_flights': [],
        'optimal_flights': [],
        'price_statistics': [],
        'comparisons': []
    }
    
    # Extract data from each result
    for result in results:
        route_info = {
            'origin': result.get('origin', 'Unknown'),
            'destination': result.get('destination', 'Unknown'),
            'searchDate': result.get('searchDate', 'Unknown'),
            'totalFlights': result.get('totalFlights', 0),
            'filename': result.get('_filename', 'Unknown')
        }
        
        cheapest = result.get('cheapestFlight', {})
        optimal = result.get('optimalFlight', {})
        price_stats = result.get('priceStatistics', {})
        
        comparison['routes'].append(route_info)
        comparison['cheapest_flights'].append({
            'route': f"{route_info['origin']} -> {route_info['destination']}",
            'date': route_info['searchDate'],
            'airline': cheapest.get('airlineName', 'Unknown'),
            'price': cheapest.get('price', 0.0)
        })
        comparison['optimal_flights'].append({
            'route': f"{route_info['origin']} -> {route_info['destination']}",
            'date': route_info['searchDate'],
            'airline': optimal.get('airlineName', 'Unknown'),
            'price': optimal.get('price', 0.0),
            'isDirect': optimal.get('isDirect', False)
        })
        comparison['price_statistics'].append({
            'route': f"{route_info['origin']} -> {route_info['destination']}",
            'date': route_info['searchDate'],
            'min': price_stats.get('min', 0.0),
            'max': price_stats.get('max', 0.0),
            'average': price_stats.get('average', 0.0),
            'median': price_stats.get('median', 0.0)
        })
    
    # Compare each pair
    for i in range(len(results)):
        for j in range(i + 1, len(results)):
            result1 = results[i]
            result2 = results[j]
            
            route1 = f"{result1.get('origin', 'Unknown')} -> {result1.get('destination', 'Unknown')}"
            route2 = f"{result2.get('origin', 'Unknown')} -> {result2.get('destination', 'Unknown')}"
            
            cheapest1 = result1.get('cheapestFlight', {}).get('price', 0.0)
            cheapest2 = result2.get('cheapestFlight', {}).get('price', 0.0)
            
            optimal1 = result1.get('optimalFlight', {}).get('price', 0.0)
            optimal2 = result2.get('optimalFlight', {}).get('price', 0.0)
            
            comparison['comparisons'].append({
                'route1': route1,
                'route2': route2,
                'date1': result1.get('searchDate', 'Unknown'),
                'date2': result2.get('searchDate', 'Unknown'),
                'cheapest1': cheapest1,
                'cheapest2': cheapest2,
                'cheapest_diff': cheapest2 - cheapest1,
                'cheapest_diff_percent': ((cheapest2 - cheapest1) / cheapest1 * 100) if cheapest1 > 0 else 0,
                'optimal1': optimal1,
                'optimal2': optimal2,
                'optimal_diff': optimal2 - optimal1,
                'optimal_diff_percent': ((optimal2 - optimal1) / optimal1 * 100) if optimal1 > 0 else 0
            })
    
    return comparison

def print_comparison_summary(comparison: Dict[str, Any]):
    """
    Print comparison summary to console.
    
    Args:
        comparison: Comparison dictionary
    """
    print("\n" + "="*80)
    print("FLIGHT SEARCH RESULTS COMPARISON")
    print("="*80)
    
    print(f"\nTotal searches compared: {comparison['total_searches']}")
    
    print("\n" + "-"*80)
    print("ROUTES SEARCHED:")
    print("-"*80)
    for route in comparison['routes']:
        print(f"  {route['origin']} -> {route['destination']} on {route['searchDate']} ({route['totalFlights']} flights)")
    
    print("\n" + "-"*80)
    print("CHEAPEST FLIGHTS:")
    print("-"*80)
    for flight in comparison['cheapest_flights']:
        print(f"  {flight['route']} on {flight['date']}: {flight['airline']} - {flight['price']:.2f} TRY")
    
    print("\n" + "-"*80)
    print("OPTIMAL FLIGHTS:")
    print("-"*80)
    for flight in comparison['optimal_flights']:
        direct = "Direct" if flight['isDirect'] else "With connections"
        print(f"  {flight['route']} on {flight['date']}: {flight['airline']} - {flight['price']:.2f} TRY ({direct})")
    
    print("\n" + "-"*80)
    print("PRICE STATISTICS:")
    print("-"*80)
    for stats in comparison['price_statistics']:
        print(f"  {stats['route']} on {stats['date']}:")
        print(f"    Min: {stats['min']:.2f} TRY, Max: {stats['max']:.2f} TRY")
        print(f"    Average: {stats['average']:.2f} TRY, Median: {stats['median']:.2f} TRY")
    
    if comparison['comparisons']:
        print("\n" + "-"*80)
        print("PAIRWISE COMPARISONS:")
        print("-"*80)
        for comp in comparison['comparisons']:
            print(f"\n  {comp['route1']} ({comp['date1']}) vs {comp['route2']} ({comp['date2']}):")
            print(f"    Cheapest: {comp['cheapest1']:.2f} TRY vs {comp['cheapest2']:.2f} TRY "
                  f"(Diff: {comp['cheapest_diff']:+.2f} TRY, {comp['cheapest_diff_percent']:+.2f}%)")
            print(f"    Optimal: {comp['optimal1']:.2f} TRY vs {comp['optimal2']:.2f} TRY "
                  f"(Diff: {comp['optimal_diff']:+.2f} TRY, {comp['optimal_diff_percent']:+.2f}%)")

def create_comparison_graphs(comparison: Dict[str, Any], output_dir='flight_comparison_graphs'):
    """
    Create graphs comparing flight search results.
    
    Args:
        comparison: Comparison dictionary
        output_dir: Output directory for graphs
    """
    os.makedirs(output_dir, exist_ok=True)
    
    # 1. Cheapest flights comparison
    if comparison['cheapest_flights']:
        plt.figure(figsize=(14, 8))
        routes = [f"{f['route']}\n{f['date']}" for f in comparison['cheapest_flights']]
        prices = [f['price'] for f in comparison['cheapest_flights']]
        colors = sns.color_palette("husl", len(routes))
        
        bars = plt.bar(range(len(routes)), prices, color=colors)
        plt.xlabel('Route and Date', fontsize=12, fontweight='bold')
        plt.ylabel('Price (TRY)', fontsize=12, fontweight='bold')
        plt.title('Cheapest Flight Prices by Route and Date', fontsize=14, fontweight='bold', pad=20)
        plt.xticks(range(len(routes)), routes, rotation=45, ha='right')
        plt.grid(axis='y', alpha=0.3)
        
        # Add value labels on bars
        for i, (bar, price) in enumerate(zip(bars, prices)):
            plt.text(bar.get_x() + bar.get_width()/2, bar.get_height() + max(prices)*0.01,
                    f'{price:.2f} TRY', ha='center', va='bottom', fontsize=9)
        
        plt.tight_layout()
        plt.savefig(f'{output_dir}/cheapest_flights_comparison.png', dpi=300, bbox_inches='tight')
        print(f"Saved graph: {output_dir}/cheapest_flights_comparison.png")
        plt.close()
    
    # 2. Optimal flights comparison
    if comparison['optimal_flights']:
        plt.figure(figsize=(14, 8))
        routes = [f"{f['route']}\n{f['date']}" for f in comparison['optimal_flights']]
        prices = [f['price'] for f in comparison['optimal_flights']]
        is_direct = [f['isDirect'] for f in comparison['optimal_flights']]
        colors = ['green' if direct else 'orange' for direct in is_direct]
        
        bars = plt.bar(range(len(routes)), prices, color=colors, alpha=0.7)
        plt.xlabel('Route and Date', fontsize=12, fontweight='bold')
        plt.ylabel('Price (TRY)', fontsize=12, fontweight='bold')
        plt.title('Optimal Flight Prices by Route and Date\n(Green=Direct, Orange=With Connections)', 
                 fontsize=14, fontweight='bold', pad=20)
        plt.xticks(range(len(routes)), routes, rotation=45, ha='right')
        plt.grid(axis='y', alpha=0.3)
        
        # Add value labels
        for i, (bar, price) in enumerate(zip(bars, prices)):
            plt.text(bar.get_x() + bar.get_width()/2, bar.get_height() + max(prices)*0.01,
                    f'{price:.2f} TRY', ha='center', va='bottom', fontsize=9)
        
        plt.tight_layout()
        plt.savefig(f'{output_dir}/optimal_flights_comparison.png', dpi=300, bbox_inches='tight')
        print(f"Saved graph: {output_dir}/optimal_flights_comparison.png")
        plt.close()
    
    # 3. Price statistics comparison
    if comparison['price_statistics']:
        df_stats = pd.DataFrame(comparison['price_statistics'])
        
        fig, axes = plt.subplots(2, 2, figsize=(16, 12))
        
        routes_dates = [f"{s['route']}\n{s['date']}" for s in comparison['price_statistics']]
        
        # Min prices
        axes[0, 0].bar(range(len(routes_dates)), df_stats['min'], color='blue', alpha=0.7)
        axes[0, 0].set_title('Minimum Prices', fontweight='bold')
        axes[0, 0].set_ylabel('Price (TRY)')
        axes[0, 0].set_xticks(range(len(routes_dates)))
        axes[0, 0].set_xticklabels(routes_dates, rotation=45, ha='right')
        axes[0, 0].grid(axis='y', alpha=0.3)
        
        # Max prices
        axes[0, 1].bar(range(len(routes_dates)), df_stats['max'], color='red', alpha=0.7)
        axes[0, 1].set_title('Maximum Prices', fontweight='bold')
        axes[0, 1].set_ylabel('Price (TRY)')
        axes[0, 1].set_xticks(range(len(routes_dates)))
        axes[0, 1].set_xticklabels(routes_dates, rotation=45, ha='right')
        axes[0, 1].grid(axis='y', alpha=0.3)
        
        # Average prices
        axes[1, 0].bar(range(len(routes_dates)), df_stats['average'], color='green', alpha=0.7)
        axes[1, 0].set_title('Average Prices', fontweight='bold')
        axes[1, 0].set_ylabel('Price (TRY)')
        axes[1, 0].set_xticks(range(len(routes_dates)))
        axes[1, 0].set_xticklabels(routes_dates, rotation=45, ha='right')
        axes[1, 0].grid(axis='y', alpha=0.3)
        
        # Median prices
        axes[1, 1].bar(range(len(routes_dates)), df_stats['median'], color='purple', alpha=0.7)
        axes[1, 1].set_title('Median Prices', fontweight='bold')
        axes[1, 1].set_ylabel('Price (TRY)')
        axes[1, 1].set_xticks(range(len(routes_dates)))
        axes[1, 1].set_xticklabels(routes_dates, rotation=45, ha='right')
        axes[1, 1].grid(axis='y', alpha=0.3)
        
        plt.suptitle('Price Statistics Comparison by Route and Date', 
                    fontsize=16, fontweight='bold', y=0.995)
        plt.tight_layout()
        plt.savefig(f'{output_dir}/price_statistics_comparison.png', dpi=300, bbox_inches='tight')
        print(f"Saved graph: {output_dir}/price_statistics_comparison.png")
        plt.close()
    
    print(f"\nAll comparison graphs saved to '{output_dir}' directory")

def save_comparison_to_json(comparison: Dict[str, Any], filename='flight_comparison_summary.json'):
    """
    Save comparison results to JSON file.
    
    Args:
        comparison: Comparison dictionary
        filename: Output filename
    """
    with open(filename, 'w', encoding='utf-8') as f:
        json.dump(comparison, f, indent=2, ensure_ascii=False)
    print(f"\nComparison summary saved to: {filename}")

def main():
    """Main function to run the comparison."""
    print("="*80)
    print("FLIGHT RESULTS COMPARISON")
    print("="*80)
    
    # Load all flight result JSON files
    results = load_json_files('flight_results_*.json')
    
    if len(results) < 1:
        print("No flight result files found. Please run the tests first.")
        sys.exit(1)
    
    # Compare results
    comparison = compare_all_results(results)
    
    if comparison is None:
        print("Cannot create comparison. Need at least 2 results.")
        sys.exit(1)
    
    # Print summary
    print_comparison_summary(comparison)
    
    # Create graphs
    print("\nCreating comparison graphs...")
    create_comparison_graphs(comparison)
    
    # Save to JSON
    save_comparison_to_json(comparison)
    
    print("\n" + "="*80)
    print("COMPARISON COMPLETE!")
    print("="*80)

if __name__ == "__main__":
    main()



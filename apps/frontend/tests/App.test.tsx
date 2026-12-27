import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { App } from '../src/app/App';

describe('DELIVERIQ App', () => {
  it('renders header and navigation tabs', () => {
    render(<App />);
    expect(screen.getByText('DELIVERIQ')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Shipments' })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Customer Chat' })).toBeInTheDocument();
  });
});

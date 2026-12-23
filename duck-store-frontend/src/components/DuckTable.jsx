import {
    Box, Paper, Table, TableBody, TableCell, TableContainer,
    TableHead, TableRow, TableSortLabel, IconButton, Tooltip
} from '@mui/material';

import EditOutlinedIcon from '@mui/icons-material/EditOutlined';

import DeleteOutlineIcon from '@mui/icons-material/DeleteOutlined';

import { CURRENCY } from '../constants/duckConstants';

const colorMap = {
    Red: '#DC2626',
    Green: '#16A34A',
    Yellow: '#EAB308',
    Black: '#171717'
};

const currencyFormatter = new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: CURRENCY
});

export default function DuckTable({ ducks, direction, onSort, onEdit, onDelete }) {
    return (
        <TableContainer component={Paper} elevation={0}
            sx={{ border: '1px solid #E2E8F0' }}>

            <Table aria-label="Duck inventory" size="small" sx={{
                minWidth: 620,
                '& .MuiTableCell-root': { px: 2, py: 1.25 },
                '& .MuiTableCell-head': { fontWeight: 700, color: 'primary.main', whiteSpace: 'nowrap' },
                '& .MuiTableCell-body': { fontVariantNumeric: 'tabular-nums' },
                '& .MuiTableRow-root:last-of-type .MuiTableCell-body': { borderBottom: 0 }
            }}>
                <TableHead sx={{ backgroundColor: '#EDF2F7' }}>
                    <TableRow>
                        <TableCell sx={{ width: 80 }}>ID</TableCell>
                        <TableCell>Color</TableCell>
                        <TableCell>Size</TableCell>
                        <TableCell align="right">Unit Price (USD)</TableCell>

                        <TableCell align="right" sortDirection={direction}>
                            <TableSortLabel active direction={direction} onClick={onSort}>
                                Quantity
                            </TableSortLabel>
                        </TableCell>

                        <TableCell align="center" sx={{ width: 120 }}>Actions</TableCell>
                    </TableRow>
                </TableHead>

                <TableBody>
                    {ducks.map((duck) => (
                        <TableRow key={duck.id} hover>
                            <TableCell>{duck.id}</TableCell>

                            <TableCell>
                                <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.25 }}>
                                    <Box sx={{
                                        width: 12,
                                        height: 12,
                                        flexShrink: 0,
                                        borderRadius: '50%',
                                        backgroundColor: colorMap[duck.color]
                                    }} />
                                    {duck.color}
                                </Box>
                            </TableCell>

                            <TableCell>{duck.size}</TableCell>

                            <TableCell align="right">
                                {currencyFormatter.format(duck.price)}
                            </TableCell>

                            <TableCell align="right" sx={{ fontWeight: 600 }}>
                                {duck.quantity.toLocaleString('en-US')}
                            </TableCell>

                            <TableCell align="center">
                                <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 0.5 }}>

                                    <Tooltip title="Edit Duck">
                                        <IconButton color="primary" size="small"
                                            aria-label={`Edit duck ${duck.id}`}
                                            onClick={() => onEdit(duck)}>
                                            <EditOutlinedIcon fontSize="small" />
                                        </IconButton>
                                    </Tooltip>

                                    <Tooltip title="Delete Duck">
                                        <IconButton color="error" size="small"
                                            aria-label={`Delete duck ${duck.id}`}
                                            onClick={() => onDelete(duck)}>
                                            <DeleteOutlineIcon fontSize="small" />
                                        </IconButton>
                                    </Tooltip>

                                </Box>
                            </TableCell>
                        </TableRow>
                    ))}

                    {ducks.length === 0 && (
                        <TableRow>
                            <TableCell colSpan={6} align="center" sx={{ py: 5 }}>
                                No ducks available in the warehouse.
                            </TableCell>
                        </TableRow>
                    )}
                </TableBody>
            </Table>
        </TableContainer>
    );
}